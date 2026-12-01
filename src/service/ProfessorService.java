package service;

import conectaBD.ConectaPostgres;
import model.Professor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProfessorService {
    private final ConectaPostgres banco;

    public ProfessorService(ConectaPostgres banco) {
        this.banco = banco;
    }

    private Connection con() {
        return banco.getConexao();
    }

    public List<Professor> listar() throws SQLException {
        return listar("");
    }

    public List<Professor> listar(String busca) throws SQLException {
        String sql = "select * from professor "
                   + " where nome_professor ilike ? or cpf_professor ilike ? or tel_professor ilike ? "
                   + " order by nome_professor";
        String termo = "%" + (busca == null ? "" : busca) + "%";
        List<Professor> lista = new ArrayList<>();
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

    public Professor buscar(int codProfessor) throws SQLException {
        String sql = "select * from professor where cod_professor = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, codProfessor);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        }
    }

    public void inserir(Professor professor) throws SQLException {
        String sql = "insert into professor (cod_professor, nome_professor, cpf_professor, tel_professor) "
                   + "values ((select coalesce(max(cod_professor), 0) + 1 from professor), ?, ?, ?)";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            preencher(ps, professor);
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new SQLException("Já existe um professor cadastrado com esse CPF.", e);
            }
            throw e;
        }
    }

    public void atualizar(Professor professor) throws SQLException {
        String sql = "update professor set nome_professor = ?, cpf_professor = ?, tel_professor = ? "
                   + "where cod_professor = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            preencher(ps, professor);
            ps.setInt(4, professor.getCodProfessor());
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new SQLException("Já existe um professor cadastrado com esse CPF.", e);
            }
            throw e;
        }
    }

    public void excluir(int codProfessor) throws SQLException {
        String sql = "delete from professor where cod_professor = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, codProfessor);
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new SQLException("Não é possível excluir: o professor possui treinos ou avaliações cadastrados.", e);
            }
            throw e;
        }
    }

    private void preencher(PreparedStatement ps, Professor professor) throws SQLException {
        ps.setString(1, professor.getNome());
        String cpf = professor.getCpf();
        ps.setString(2, cpf == null || cpf.isBlank() ? null : cpf);
        ps.setString(3, professor.getTelefone());
    }

    private Professor montar(ResultSet rs) throws SQLException {
        return new Professor(
                rs.getInt("cod_professor"),
                rs.getString("nome_professor"),
                rs.getString("cpf_professor"),
                rs.getString("tel_professor"));
    }
}
