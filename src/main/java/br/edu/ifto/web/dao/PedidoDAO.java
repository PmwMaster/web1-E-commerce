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

    private static final Logger LOG = Logger.getLogger(PedidoDAO.class.getName());

    private static final String SQL_INSERIR_PEDIDO =
        "INSERT INTO pedido (usuario_id, data_hora, total) VALUES (?, ?, ?) RETURNING id";

    private static final String SQL_INSERIR_ITEM =
        "INSERT INTO pedido_item (pedido_id, produto_id, quantidade, preco_unitario) VALUES (?, ?, ?, ?)";

    private static final String SQL_BUSCAR_DO_USUARIO =
        "SELECT p.id, p.data_hora, p.total, "
            + "       i.id AS item_id, i.quantidade, i.preco_unitario, "
            + "       pr.id AS produto_id, pr.nome, pr.descricao, pr.preco, pr.ativo "
            + "FROM pedido p "
            + "JOIN pedido_item i ON i.pedido_id = p.id "
            + "JOIN produto pr ON pr.id = i.produto_id "
            + "WHERE p.id = ? AND p.usuario_id = ? "
            + "ORDER BY i.id";

    private static final String SQL_LISTAR_DO_USUARIO =
        "SELECT p.id, p.data_hora, p.total, COALESCE(SUM(i.quantidade), 0) AS qtd "
            + "FROM pedido p LEFT JOIN pedido_item i ON i.pedido_id = p.id "
            + "WHERE p.usuario_id = ? "
            + "GROUP BY p.id, p.data_hora, p.total "
            + "ORDER BY p.data_hora DESC, p.id DESC";

    /**
     * Grava o pedido e todos os seus itens em UMA transação JDBC.
     * Se qualquer INSERT falhar, é feito rollback e nada é persistido.
     *
     * @return o id gerado para o pedido (também atribuído ao objeto)
     */
    public int salvar(Pedido pedido) {
        if (pedido.getItens().isEmpty()) {
            throw new IllegalArgumentException("Não é possível gravar um pedido sem itens.");
        }
        try (Connection conexao = ConnectionFactory.getConnection()) {
            conexao.setAutoCommit(false); // início da transação
            try {
                if (pedido.getDataHora() == null) {
                    pedido.setDataHora(Datas.agora());
                }
                int idPedido = inserirPedido(conexao, pedido);
                inserirItens(conexao, idPedido, pedido.getItens());

                conexao.commit();
                pedido.setId(idPedido);
                return idPedido;
            } catch (SQLException | RuntimeException e) {
                rollback(conexao);
                throw e;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao gravar o pedido. Nenhum dado foi salvo.", e);
        }
    }

    private int inserirPedido(Connection conexao, Pedido pedido) throws SQLException {
        try (PreparedStatement stmt = conexao.prepareStatement(SQL_INSERIR_PEDIDO)) {
            stmt.setInt(1, pedido.getUsuario().getId());
            stmt.setTimestamp(2, Timestamp.valueOf(pedido.getDataHora()));
            stmt.setBigDecimal(3, pedido.getTotal());
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("O banco não retornou o id do pedido.");
                }
                return rs.getInt(1);
            }
        }
    }

    private void inserirItens(Connection conexao, int idPedido, List<PedidoItem> itens) throws SQLException {
        try (PreparedStatement stmt = conexao.prepareStatement(SQL_INSERIR_ITEM)) {
            for (PedidoItem item : itens) {
                stmt.setInt(1, idPedido);
                stmt.setInt(2, item.getProduto().getId());
                stmt.setInt(3, item.getQuantidade());
                stmt.setBigDecimal(4, item.getPrecoUnitario());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private void rollback(Connection conexao) {
        try {
            conexao.rollback();
            LOG.warning("Rollback executado: o pedido não foi gravado.");
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Falha ao executar rollback.", e);
        }
    }

    /** Busca um pedido (com itens) garantindo que pertence ao usuário informado. */
    public Optional<Pedido> buscarDoUsuario(int idPedido, int idUsuario) {
        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_BUSCAR_DO_USUARIO)) {
            stmt.setInt(1, idPedido);
            stmt.setInt(2, idUsuario);
            try (ResultSet rs = stmt.executeQuery()) {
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
                        rs.getBoolean("ativo"));
                    PedidoItem item = new PedidoItem(produto, rs.getInt("quantidade"), rs.getBigDecimal("preco_unitario"));
                    item.setId(rs.getInt("item_id"));
                    pedido.adicionarItem(item);
                    pedido.setTotal(rs.getBigDecimal("total"));
                }
                return Optional.ofNullable(pedido);
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar o pedido " + idPedido + ".", e);
        }
    }

    /** Lista os pedidos do usuário (sem os itens), do mais recente para o mais antigo. */
    public List<ResumoPedido> listarDoUsuario(int idUsuario) {
        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_LISTAR_DO_USUARIO)) {
            stmt.setInt(1, idUsuario);
            try (ResultSet rs = stmt.executeQuery()) {
                List<ResumoPedido> pedidos = new ArrayList<>();
                while (rs.next()) {
                    Pedido pedido = new Pedido();
                    pedido.setId(rs.getInt("id"));
                    pedido.setDataHora(rs.getTimestamp("data_hora").toLocalDateTime());
                    pedido.setTotal(rs.getBigDecimal("total"));
                    pedidos.add(new ResumoPedido(pedido, rs.getInt("qtd")));
                }
                return pedidos;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar pedidos do usuário.", e);
        }
    }

    /** Linha da listagem "Meus pedidos". */
    public static class ResumoPedido {
        private final Pedido pedido;
        private final int quantidadeItens;

        public ResumoPedido(Pedido pedido, int quantidadeItens) {
            this.pedido = pedido;
            this.quantidadeItens = quantidadeItens;
        }

        public Pedido getPedido() { return pedido; }
        public int getQuantidadeItens() { return quantidadeItens; }
    }
}
