package br.edu.ifto.web.dao;

import br.edu.ifto.web.model.Produto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProdutoDAO {

    private static final String QUERY_ATIVOS =
        "SELECT id, nome, descricao, preco, ativo FROM produto WHERE ativo = TRUE ORDER BY id";

    private static final String QUERY_POR_ID =
        "SELECT id, nome, descricao, preco, ativo FROM produto WHERE id = ? AND ativo = TRUE";

    public List<Produto> listarAtivos() {
        List<Produto> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(QUERY_ATIVOS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(construirProduto(rs));
            }
            return lista;
        } catch (SQLException ex) {
            throw new DAOException("Falha ao carregar lista de produtos.", ex);
        }
    }

    public Optional<Produto> buscarAtivoPorId(int id) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(QUERY_POR_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(construirProduto(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DAOException("Falha ao buscar o produto de id " + id + ".", ex);
        }
    }

    private Produto construirProduto(ResultSet rs) throws SQLException {
        Produto p = new Produto();
        p.setId(rs.getInt("id"));
        p.setNome(rs.getString("nome"));
        p.setDescricao(rs.getString("descricao"));
        p.setPreco(rs.getBigDecimal("preco"));
        p.setAtivo(rs.getBoolean("ativo"));
        return p;
    }
}
