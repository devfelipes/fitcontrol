package service;

import conectaBD.ConectaPostgres;
import model.Plano;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlanoService {
    private final ConectaPostgres banco;

    public PlanoService(ConectaPostgres banco) {
        this.banco = banco;
    }

    public List<Plano> listar() throws SQLException {
        String sql = "select * from plano order by valor_plano";
        List<Plano> lista = new ArrayList<>();
        try (PreparedStatement ps = banco.getConexao().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Plano(
                        rs.getInt("cod_plano"),
                        rs.getString("nome_plano"),
                        rs.getBigDecimal("valor_plano"),
                        rs.getInt("duracao_plano")));
            }
        }
        return lista;
    }
}
