package service;

import conectaBD.ConectaPostgres;
import model.Avaliacao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AvaliacaoService {
    private final ConectaPostgres banco;

    public AvaliacaoService(ConectaPostgres banco) {
        this.banco = banco;
    }

    private Connection con() {
        return banco.getConexao();
    }

    public List<Avaliacao> listar(String busca) throws SQLException {
        String sql = "select av.*, a.nome_aluno, p.nome_professor, "
                   + "       func_calcular_imc(av.cod_avaliacao) as imc "
                   + "  from avaliacao_fisica av "
                   + " inner join aluno a on a.cod_aluno = av.cod_aluno "
                   + " inner join professor p on p.cod_professor = av.cod_professor "
                   + " where a.nome_aluno ilike ? or p.nome_professor ilike ? "
                   + " order by av.dt_avaliacao desc, a.nome_aluno";
        String termo = "%" + (busca == null ? "" : busca) + "%";
        List<Avaliacao> lista = new ArrayList<>();
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setString(1, termo);
            ps.setString(2, termo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Avaliacao av = montar(rs);
                    av.setImc(rs.getBigDecimal("imc"));
                    lista.add(av);
                }
            }
        }
        return lista;
    }

    public Avaliacao buscar(int codAvaliacao) throws SQLException {
        String sql = "select av.*, a.nome_aluno, p.nome_professor "
                   + "  from avaliacao_fisica av "
                   + " inner join aluno a on a.cod_aluno = av.cod_aluno "
                   + " inner join professor p on p.cod_professor = av.cod_professor "
                   + " where av.cod_avaliacao = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, codAvaliacao);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        }
    }

    public void inserir(Avaliacao avaliacao) throws SQLException {
        int novoCodigo;
        try (PreparedStatement ps = con().prepareStatement("select coalesce(max(cod_avaliacao), 0) + 1 from avaliacao_fisica");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            novoCodigo = rs.getInt(1);
        }

        String sql = "insert into avaliacao_fisica (cod_avaliacao, cod_aluno, cod_professor, dt_avaliacao, "
                   + "peso_avaliacao, altura_avaliacao, percentual_gordura, obs_avaliacao) "
                   + "values (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, novoCodigo);
            preencher(ps, avaliacao, 2);
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("22003".equals(e.getSQLState())) {
                throw new SQLException("Valor muito grande: peso, altura e gordura aceitam no máximo 999,99.", e);
            }
            throw e;
        }
    }

    public void atualizar(Avaliacao avaliacao) throws SQLException {
        String sql = "update avaliacao_fisica set cod_aluno = ?, cod_professor = ?, dt_avaliacao = ?, "
                   + "peso_avaliacao = ?, altura_avaliacao = ?, percentual_gordura = ?, obs_avaliacao = ? "
                   + "where cod_avaliacao = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            preencher(ps, avaliacao, 1);
            ps.setInt(8, avaliacao.getCodAvaliacao());
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("22003".equals(e.getSQLState())) {
                throw new SQLException("Valor muito grande: peso, altura e gordura aceitam no máximo 999,99.", e);
            }
            throw e;
        }
    }

    public void excluir(int codAvaliacao) throws SQLException {
        String sql = "delete from avaliacao_fisica where cod_avaliacao = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, codAvaliacao);
            ps.executeUpdate();
        }
    }

    private void preencher(PreparedStatement ps, Avaliacao av, int inicio) throws SQLException {
        ps.setInt(inicio, av.getCodAluno());
        ps.setInt(inicio + 1, av.getCodProfessor());
        ps.setDate(inicio + 2, Date.valueOf(av.getData()));
        ps.setBigDecimal(inicio + 3, av.getPeso());
        ps.setBigDecimal(inicio + 4, av.getAltura());
        ps.setBigDecimal(inicio + 5, av.getPercentualGordura());
        if (av.getObservacao() == null || av.getObservacao().isBlank()) {
            ps.setNull(inicio + 6, java.sql.Types.VARCHAR);
        } else {
            ps.setString(inicio + 6, av.getObservacao());
        }
    }

    private Avaliacao montar(ResultSet rs) throws SQLException {
        Avaliacao av = new Avaliacao();
        av.setCodAvaliacao(rs.getInt("cod_avaliacao"));
        av.setCodAluno(rs.getInt("cod_aluno"));
        av.setCodProfessor(rs.getInt("cod_professor"));
        av.setData(rs.getDate("dt_avaliacao").toLocalDate());
        av.setPeso(rs.getBigDecimal("peso_avaliacao"));
        av.setAltura(rs.getBigDecimal("altura_avaliacao"));
        av.setPercentualGordura(rs.getBigDecimal("percentual_gordura"));
        av.setObservacao(rs.getString("obs_avaliacao"));
        av.setNomeAluno(rs.getString("nome_aluno"));
        av.setNomeProfessor(rs.getString("nome_professor"));
        return av;
    }
}
