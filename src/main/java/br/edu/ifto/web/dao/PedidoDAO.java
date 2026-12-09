package br.edu.ifto.web.dao;

import br.edu.ifto.web.model.Pedido;
import br.edu.ifto.web.model.PedidoItem;
import br.edu.ifto.web.model.Produto;
import br.edu.ifto.web.util.Datas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PedidoDAO {

    private static final Logger LOGGER = Logger.getLogger(PedidoDAO.class.getName());

    private static final String INSERT_PEDIDO =
        "INSERT INTO pedido (usuario_id, data_hora, total) VALUES (?, ?, ?) RETURNING id";

    private static final String INSERT_ITEM =
        "INSERT INTO pedido_item (pedido_id, produto_id, quantidade, preco_unitario) VALUES (?, ?, ?, ?)";

    private static final String SELECT_DETALHES_PEDIDO =
        "SELECT p.id, p.data_hora, p.total, "
            + "i.id AS item_id, i.quantidade, i.preco_unitario, "
            + "pr.id AS produto_id, pr.nome, pr.descricao, pr.preco, pr.ativo "
            + "FROM pedido p "
            + "INNER JOIN pedido_item i ON i.pedido_id = p.id "
            + "INNER JOIN produto pr ON pr.id = i.produto_id "
            + "WHERE p.id = ? AND p.usuario_id = ? "
            + "ORDER BY i.id";

    private static final String SELECT_RESUMO_USUARIO =
        "SELECT p.id, p.data_hora, p.total, COALESCE(SUM(i.quantidade), 0) AS total_itens "
            + "FROM pedido p "
            + "LEFT JOIN pedido_item i ON i.pedido_id = p.id "
            + "WHERE p.usuario_id = ? "
            + "GROUP BY p.id, p.data_hora, p.total "
            + "ORDER BY p.data_hora DESC, p.id DESC";

    public int salvar(Pedido pedido) {
        if (pedido.getItens().isEmpty()) {
            throw new IllegalArgumentException("O pedido precisa ter pelo menos um item.");
        }

        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (pedido.getDataHora() == null) {
                    pedido.setDataHora(Datas.agora());
                }
                int pedidoId = gravarCabecalho(conn, pedido);
                gravarItens(conn, pedidoId, pedido.getItens());

                conn.commit();
                pedido.setId(pedidoId);
                return pedidoId;
            } catch (SQLException | RuntimeException ex) {
                desfazerTransacao(conn);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DAOException("Não foi possível salvar o pedido no banco.", ex);
        }
    }

    private int gravarCabecalho(Connection conn, Pedido pedido) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_PEDIDO)) {
            ps.setInt(1, pedido.getUsuario().getId());
            ps.setTimestamp(2, Timestamp.valueOf(pedido.getDataHora()));
            ps.setBigDecimal(3, pedido.getTotal());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("Falha ao obter o identificador gerado para o pedido.");
            }
        }
    }

    private void gravarItens(Connection conn, int pedidoId, List<PedidoItem> itens) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_ITEM)) {
            for (PedidoItem item : itens) {
                ps.setInt(1, pedidoId);
                ps.setInt(2, item.getProduto().getId());
                ps.setInt(3, item.getQuantidade());
                ps.setBigDecimal(4, item.getPrecoUnitario());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void desfazerTransacao(Connection conn) {
        try {
            conn.rollback();
            LOGGER.warning("Transação revertida (rollback) ao gravar pedido.");
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Erro ao executar rollback da transação.", ex);
        }
    }

    public Optional<Pedido> buscarDoUsuario(int idPedido, int idUsuario) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_DETALHES_PEDIDO)) {

            ps.setInt(1, idPedido);
            ps.setInt(2, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                Pedido pedido = null;
                while (rs.next()) {
                    if (pedido == null) {
                        pedido = new Pedido();
                        pedido.setId(rs.getInt("id"));
                        pedido.setDataHora(rs.getTimestamp("data_hora").toLocalDateTime());
                    }

                    Produto produto = new Produto(
                        rs.getInt("produto_id"),
                        rs.getString("nome"),
                        rs.getString("descricao"),
                        rs.getBigDecimal("preco"),
                        rs.getBoolean("ativo")
                    );

                    PedidoItem item = new PedidoItem(
                        produto,
                        rs.getInt("quantidade"),
                        rs.getBigDecimal("preco_unitario")
                    );
                    item.setId(rs.getInt("item_id"));

                    pedido.adicionarItem(item);
                    pedido.setTotal(rs.getBigDecimal("total"));
                }
                return Optional.ofNullable(pedido);
            }
        } catch (SQLException ex) {
            throw new DAOException("Erro ao consultar o pedido " + idPedido + ".", ex);
        }
    }

    public List<ResumoPedido> listarDoUsuario(int idUsuario) {
        List<ResumoPedido> resumos = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_RESUMO_USUARIO)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pedido pedido = new Pedido();
                    pedido.setId(rs.getInt("id"));
                    pedido.setDataHora(rs.getTimestamp("data_hora").toLocalDateTime());
                    pedido.setTotal(rs.getBigDecimal("total"));

                    resumos.add(new ResumoPedido(pedido, rs.getInt("total_itens")));
                }
            }
            return resumos;
        } catch (SQLException ex) {
            throw new DAOException("Erro ao listar os pedidos do usuário.", ex);
        }
    }

    public static class ResumoPedido {
        private final Pedido pedido;
        private final int quantidadeItens;

        public ResumoPedido(Pedido pedido, int quantidadeItens) {
            this.pedido = pedido;
            this.quantidadeItens = quantidadeItens;
        }

        public Pedido getPedido() {
            return pedido;
        }

        public int getQuantidadeItens() {
            return quantidadeItens;
        }
    }
}
