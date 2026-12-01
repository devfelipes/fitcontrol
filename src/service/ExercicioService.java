package service;

import conectaBD.ConectaPostgres;
import model.Exercicio;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ExercicioService {
    private final ConectaPostgres banco;

    public ExercicioService(ConectaPostgres banco) {
        this.banco = banco;
    }

    public List<Exercicio> listar() throws SQLException {
        String sql = "select e.cod_exercicio, e.nome_exercicio, e.descricao_exercicio, g.nome_grupo "
                   + "  from exercicio e "
                   + " inner join grupo_muscular g on g.cod_grupo = e.grupo_muscular "
                   + " order by g.nome_grupo, e.nome_exercicio";
        List<Exercicio> lista = new ArrayList<>();
        try (PreparedStatement ps = banco.getConexao().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Exercicio(
                        rs.getInt("cod_exercicio"),
                        rs.getString("nome_exercicio"),
                        rs.getString("descricao_exercicio"),
                        rs.getString("nome_grupo")));
            }
        }
        return lista;
    }
}
