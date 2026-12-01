package service;

import conectaBD.ConectaPostgres;
import model.ItemTreino;
import model.Treino;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TreinoService {
    private final ConectaPostgres banco;

    public TreinoService(ConectaPostgres banco) {
        this.banco = banco;
    }

    private Connection con() {
        return banco.getConexao();
    }

    public List<Treino> listar(String busca) throws SQLException {
        String sql = "select t.*, a.nome_aluno, p.nome_professor, count(et.cod_exercicio) as qtd_exercicios "
                   + "  from treino t "
                   + " inner join aluno a on a.cod_aluno = t.cod_aluno "
                   + " inner join professor p on p.cod_professor = t.cod_professor "
                   + "  left join exercicio_treino et on et.cod_treino = t.cod_treino "
                   + " where a.nome_aluno ilike ? or p.nome_professor ilike ? "
                   + "    or t.nome_treino ilike ? or t.objetivo_treino ilike ? "
                   + " group by t.cod_treino, a.nome_aluno, p.nome_professor "
                   + " order by a.nome_aluno, t.nome_treino";
        String termo = "%" + (busca == null ? "" : busca) + "%";
        List<Treino> lista = new ArrayList<>();
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, termo);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Treino t = montar(rs);
                t.setQtdExercicios(rs.getInt("qtd_exercicios"));
                lista.add(t);
            }
        }
        return lista;
    }

    public Treino buscar(int codTreino) throws SQLException {
        String sql = "select t.*, a.nome_aluno, p.nome_professor "
                   + "  from treino t "
                   + " inner join aluno a on a.cod_aluno = t.cod_aluno "
                   + " inner join professor p on p.cod_professor = t.cod_professor "
                   + " where t.cod_treino = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, codTreino);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        }
    }

    public int inserir(Treino treino) throws SQLException {
        int novoCodigo;
        try (PreparedStatement ps = con().prepareStatement("select coalesce(max(cod_treino), 0) + 1 from treino");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            novoCodigo = rs.getInt(1);
        }

        String sql = "insert into treino (cod_treino, cod_professor, cod_aluno, nome_treino, objetivo_treino, dt_criacao_treino) "
                   + "values (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, novoCodigo);
            preencher(ps, treino, 2);
            ps.executeUpdate();
        }
        return novoCodigo;
    }

    public void atualizar(Treino treino) throws SQLException {
        String sql = "update treino set cod_professor = ?, cod_aluno = ?, nome_treino = ?, "
                   + "objetivo_treino = ?, dt_criacao_treino = ? where cod_treino = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            preencher(ps, treino, 1);
            ps.setInt(6, treino.getCodTreino());
            ps.executeUpdate();
        }
    }

    public void excluir(int codTreino) throws SQLException {
        Connection con = con();
        con.setAutoCommit(false);
        try (PreparedStatement itens = con.prepareStatement("delete from exercicio_treino where cod_treino = ?");
             PreparedStatement treino = con.prepareStatement("delete from treino where cod_treino = ?")) {
            itens.setInt(1, codTreino);
            itens.executeUpdate();
            treino.setInt(1, codTreino);
            treino.executeUpdate();
            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

    private void preencher(PreparedStatement ps, Treino treino, int inicio) throws SQLException {
        ps.setInt(inicio, treino.getCodProfessor());
        ps.setInt(inicio + 1, treino.getCodAluno());
        ps.setString(inicio + 2, treino.getNome());
        ps.setString(inicio + 3, treino.getObjetivo());
        ps.setDate(inicio + 4, Date.valueOf(treino.getDataCriacao()));
    }

    private Treino montar(ResultSet rs) throws SQLException {
        Treino t = new Treino();
        t.setCodTreino(rs.getInt("cod_treino"));
        t.setCodAluno(rs.getInt("cod_aluno"));
        t.setCodProfessor(rs.getInt("cod_professor"));
        t.setNome(rs.getString("nome_treino"));
        t.setObjetivo(rs.getString("objetivo_treino"));
        t.setDataCriacao(rs.getDate("dt_criacao_treino").toLocalDate());
        t.setNomeAluno(rs.getString("nome_aluno"));
        t.setNomeProfessor(rs.getString("nome_professor"));
        return t;
    }

    public List<ItemTreino> listarItens(int codTreino) throws SQLException {
        String sql = "select et.*, e.nome_exercicio, g.nome_grupo "
                   + "  from exercicio_treino et "
                   + " inner join exercicio e on e.cod_exercicio = et.cod_exercicio "
                   + " inner join grupo_muscular g on g.cod_grupo = e.grupo_muscular "
                   + " where et.cod_treino = ? "
                   + " order by et.ordem_exercicio";
        List<ItemTreino> lista = new ArrayList<>();
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, codTreino);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ItemTreino item = new ItemTreino();
                    item.setCodTreino(rs.getInt("cod_treino"));
                    item.setCodExercicio(rs.getInt("cod_exercicio"));
                    item.setSeries(rs.getInt("series_exercicio"));
                    item.setRepeticoes(rs.getInt("repeticoes_exercicio"));
                    item.setCarga(rs.getBigDecimal("carga_exercicio"));
                    item.setOrdem(rs.getInt("ordem_exercicio"));
                    item.setNomeExercicio(rs.getString("nome_exercicio"));
                    item.setGrupoMuscular(rs.getString("nome_grupo"));
                    lista.add(item);
                }
            }
        }
        return lista;
    }

    public void adicionarItem(ItemTreino item) throws SQLException {
        String sql = "insert into exercicio_treino (cod_exercicio, cod_treino, series_exercicio, "
                   + "repeticoes_exercicio, carga_exercicio, ordem_exercicio) values (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, item.getCodExercicio());
            ps.setInt(2, item.getCodTreino());
            ps.setInt(3, item.getSeries());
            ps.setInt(4, item.getRepeticoes());
            ps.setBigDecimal(5, item.getCarga());
            ps.setInt(6, item.getOrdem());
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new SQLException("Esse exercício já está neste treino. Para mudar séries/carga, remova e adicione de novo.");
            }
            throw e;
        }
    }

    public void removerItem(int codTreino, int codExercicio) throws SQLException {
        String sql = "delete from exercicio_treino where cod_treino = ? and cod_exercicio = ?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, codTreino);
            ps.setInt(2, codExercicio);
            ps.executeUpdate();
        }
    }
}
