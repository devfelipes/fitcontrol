package service;

import conectaBD.ConectaPostgres;
import model.Aluno;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AlunoService {
    private final ConectaPostgres banco;

    public AlunoService(ConectaPostgres banco) {
        this.banco = banco;
    }

    private Connection con() {
        return banco.getConexao();
    }

    public List<Aluno> listar() throws SQLException {
        return listar("");
    }

    public List<Aluno> listar(String busca) throws SQLException {
        String sql = "select * from aluno "
                   + " where nome_aluno ilike ? or cpf_aluno ilike ? or email_aluno ilike ? "
                   + " order by nome_aluno";
        String termo = "%" + (busca == null ? "" : busca) + "%";
        List<Aluno> lista = new ArrayList<>();
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setString(1, termo);
            ps.setString(2, termo);
            ps.setString(3, termo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montar(rs));
                }
            }
        }
        return lista;
    }

    public Aluno buscar(int codAluno) throws SQLException {
        String sql = "select * from aluno where cod_aluno = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, codAluno);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        }
    }

    public void inserir(Aluno aluno) throws SQLException {
        String sql = "insert into aluno (cod_aluno, nome_aluno, cpf_aluno, dt_nasc_aluno, tel_aluno, email_aluno) "
                   + "values ((select coalesce(max(cod_aluno), 0) + 1 from aluno), ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            preencher(ps, aluno);
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new SQLException("Já existe um aluno cadastrado com esse CPF.");
            }
            throw e;
        }
    }

    public void atualizar(Aluno aluno) throws SQLException {
        String sql = "update aluno set nome_aluno = ?, cpf_aluno = ?, dt_nasc_aluno = ?, tel_aluno = ?, email_aluno = ? "
                   + "where cod_aluno = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            preencher(ps, aluno);
            ps.setInt(6, aluno.getCodAluno());
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new SQLException("Já existe um aluno cadastrado com esse CPF.");
            }
            throw e;
        }
    }

    public void excluir(int codAluno) throws SQLException {
        String sql = "delete from aluno where cod_aluno = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, codAluno);
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new SQLException("Não é possível excluir");
            }
            throw e;
        }
    }

    private void preencher(PreparedStatement ps, Aluno aluno) throws SQLException {
        ps.setString(1, aluno.getNome());
        ps.setString(2, aluno.getCpf());
        ps.setDate(3, Date.valueOf(aluno.getDataNascimento()));
        ps.setString(4, aluno.getTelefone());
        ps.setString(5, aluno.getEmail());
    }

    private Aluno montar(ResultSet rs) throws SQLException {
        return new Aluno(
                rs.getInt("cod_aluno"),
                rs.getString("nome_aluno"),
                rs.getString("cpf_aluno"),
                rs.getDate("dt_nasc_aluno").toLocalDate(),
                rs.getString("tel_aluno"),
                rs.getString("email_aluno"));
    }
}
