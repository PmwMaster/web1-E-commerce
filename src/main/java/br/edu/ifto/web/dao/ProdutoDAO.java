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

    private static final String SQL_LISTAR_ATIVOS =
        "SELECT id, nome, descricao, preco, ativo FROM produto WHERE ativo = TRUE ORDER BY id";

    private static final String SQL_BUSCAR_ATIVO_POR_ID =
        "SELECT id, nome, descricao, preco, ativo FROM produto WHERE id = ? AND ativo = TRUE";

    public List<Produto> listarAtivos() {
        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_LISTAR_ATIVOS);
             ResultSet rs = stmt.executeQuery()) {
            List<Produto> produtos = new ArrayList<>();
            while (rs.next()) {
                produtos.add(mapear(rs));
            }
            return produtos;
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar produtos.", e);
        }
    }

    public Optional<Produto> buscarAtivoPorId(int id) {
        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_BUSCAR_ATIVO_POR_ID)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar produto " + id + ".", e);
        }
    }

    private Produto mapear(ResultSet rs) throws SQLException {
        return new Produto(
            rs.getInt("id"),
            rs.getString("nome"),
            rs.getString("descricao"),
            rs.getBigDecimal("preco"),
            rs.getBoolean("ativo"));
    }
}
