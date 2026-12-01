package service;

import conectaBD.ConectaPostgres;
import model.Matricula;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MatriculaService {
    private final ConectaPostgres banco;

    public MatriculaService(ConectaPostgres banco) {
        this.banco = banco;
    }

    public List<Matricula> listar(String busca, String situacao) throws SQLException {
        String termo = "%" + (busca == null ? "" : busca) + "%";

        if ("ativas".equals(situacao)) {
            return listarAtivasPelaView(termo);
        }

        String sql = "select m.cod_matricula, a.nome_aluno, a.tel_aluno, p.nome_plano, p.valor_plano, "
                   + "       m.dt_inicio_matricula, m.dt_fim_matricula, m.status_matricula "
                   + "  from matricula m "
                   + " inner join aluno a on a.cod_aluno = m.cod_aluno "
                   + " inner join plano p on p.cod_plano = m.cod_plano "
                   + " where (a.nome_aluno ilike ? or p.nome_plano ilike ?) "
                   + ("inativas".equals(situacao) ? " and m.status_matricula = false " : "")
                   + " order by m.status_matricula desc, a.nome_aluno, m.dt_inicio_matricula desc";

        List<Matricula> lista = new ArrayList<>();
        try (PreparedStatement ps = banco.getConexao().prepareStatement(sql)) {
            ps.setString(1, termo);
            ps.setString(2, termo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montar(rs, rs.getBoolean("status_matricula")));
                }
            }
        }
        return lista;
    }

    private List<Matricula> listarAtivasPelaView(String termo) throws SQLException {
        String sql = "select * from vw_matriculas_ativas "
                   + " where nome_aluno ilike ? or nome_plano ilike ? "
                   + " order by nome_aluno";
        List<Matricula> lista = new ArrayList<>();
        try (PreparedStatement ps = banco.getConexao().prepareStatement(sql)) {
            ps.setString(1, termo);
            ps.setString(2, termo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montar(rs, true));
                }
            }
        }
        return lista;
    }

    private Matricula montar(ResultSet rs, boolean ativa) throws SQLException {
        return new Matricula(
                rs.getInt("cod_matricula"),
                rs.getString("nome_aluno"),
                rs.getString("tel_aluno"),
                rs.getString("nome_plano"),
                rs.getBigDecimal("valor_plano"),
                rs.getDate("dt_inicio_matricula").toLocalDate(),
                rs.getDate("dt_fim_matricula").toLocalDate(),
                ativa);
    }

    public void inativar(int codMatricula) throws SQLException {
        String sql = "update matricula set status_matricula = false where cod_matricula = ?";
        try (PreparedStatement ps = banco.getConexao().prepareStatement(sql)) {
            ps.setInt(1, codMatricula);
            ps.executeUpdate();
        }
    }

    public void matricular(int codAluno, int codPlano) throws SQLException {
        int novoCodigo;
        try (PreparedStatement ps = banco.getConexao().prepareStatement(
                "select coalesce(max(cod_matricula), 0) + 1 from matricula");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            novoCodigo = rs.getInt(1);
        }

        try (CallableStatement cs = banco.getConexao().prepareCall("call proc_realizar_matricula(?, ?, ?)")) {
            cs.setInt(1, novoCodigo);
            cs.setInt(2, codAluno);
            cs.setInt(3, codPlano);
            cs.execute();
        }
    }
}
