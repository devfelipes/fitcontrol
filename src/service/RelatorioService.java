package service;

import conectaBD.ConectaPostgres;
import model.AvaliacaoImc;
import model.ProfessorTreinos;
import model.ReceitaPlano;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RelatorioService {
    private final ConectaPostgres banco;

    public RelatorioService(ConectaPostgres banco) {
        this.banco = banco;
    }

    public List<ReceitaPlano> planosMaisVendidos(int minimoAlunos) throws SQLException {
        String sql = "select p.nome_plano, count(m.cod_matricula) as qtd_alunos_ativos, "
                   + "       sum(p.valor_plano) as receita_total "
                   + "  from plano p "
                   + " inner join matricula m on m.cod_plano = p.cod_plano "
                   + " where m.status_matricula = true "
                   + " group by p.cod_plano, p.nome_plano "
                   + "having count(m.cod_matricula) >= ? "
                   + " order by qtd_alunos_ativos desc";
        List<ReceitaPlano> lista = new ArrayList<>();
        try (PreparedStatement ps = banco.getConexao().prepareStatement(sql)) {
            ps.setInt(1, minimoAlunos);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ReceitaPlano(
                            rs.getString("nome_plano"),
                            rs.getInt("qtd_alunos_ativos"),
                            rs.getBigDecimal("receita_total")));
                }
            }
        }
        return lista;
    }

    public List<ProfessorTreinos> professoresComMaisTreinos(int minimoTreinos) throws SQLException {
        String sql = "select pr.nome_professor, count(t.cod_treino) as qtd_treinos "
                   + "  from professor pr "
                   + " inner join treino t on t.cod_professor = pr.cod_professor "
                   + " group by pr.cod_professor, pr.nome_professor "
                   + "having count(t.cod_treino) >= ? "
                   + " order by qtd_treinos desc";
        List<ProfessorTreinos> lista = new ArrayList<>();
        try (PreparedStatement ps = banco.getConexao().prepareStatement(sql)) {
            ps.setInt(1, minimoTreinos);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ProfessorTreinos(rs.getString("nome_professor"), rs.getInt("qtd_treinos")));
                }
            }
        }
        return lista;
    }

    public List<AvaliacaoImc> avaliacoesComImc() throws SQLException {
        String sql = "select a.nome_aluno, p.nome_professor, av.dt_avaliacao, av.peso_avaliacao, "
                   + "       av.altura_avaliacao, av.percentual_gordura, "
                   + "       func_calcular_imc(av.cod_avaliacao) as imc "
                   + "  from avaliacao_fisica av "
                   + " inner join aluno a on a.cod_aluno = av.cod_aluno "
                   + " inner join professor p on p.cod_professor = av.cod_professor "
                   + " order by imc desc";
        List<AvaliacaoImc> lista = new ArrayList<>();
        try (PreparedStatement ps = banco.getConexao().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new AvaliacaoImc(
                        rs.getString("nome_aluno"),
                        rs.getString("nome_professor"),
                        rs.getDate("dt_avaliacao").toLocalDate(),
                        rs.getBigDecimal("peso_avaliacao"),
                        rs.getBigDecimal("altura_avaliacao"),
                        rs.getBigDecimal("percentual_gordura"),
                        rs.getBigDecimal("imc")));
            }
        }
        return lista;
    }
}
