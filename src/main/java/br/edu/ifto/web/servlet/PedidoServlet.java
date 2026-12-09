package br.edu.ifto.web.servlet;

import br.edu.ifto.web.dao.DAOException;
import br.edu.ifto.web.dao.PedidoDAO;
import br.edu.ifto.web.filter.AutenticacaoFilter;
import br.edu.ifto.web.model.Carrinho;
import br.edu.ifto.web.model.Pedido;
import br.edu.ifto.web.model.Usuario;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * POST /pedidos        → confirma a compra: grava pedido + itens (transação) e limpa o carrinho.
 * GET  /pedidos?id=N   → exibe a confirmação/detalhes de um pedido do usuário.
 * GET  /pedidos        → lista os pedidos do usuário.
 * Protegido pelo AutenticacaoFilter.
 */
@WebServlet("/pedidos")
public class PedidoServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(PedidoServlet.class.getName());

    private final PedidoDAO pedidoDAO = new PedidoDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 1. usuário autenticado (o Filter já garantiu que existe)
        Usuario usuario = usuarioLogado(request);
        // 2. itens do carrinho
        Carrinho carrinho = CarrinhoSessao.obter(request);
        if (carrinho.isVazio()) {
            response.sendRedirect(request.getContextPath() + "/carrinho");
            return;
        }

        Pedido pedido = Pedido.doCarrinho(usuario, carrinho);
        try {
            // 3, 4 e 5. grava pedido e itens em uma única transação JDBC
            int idPedido = pedidoDAO.salvar(pedido);
            // 6. limpa o carrinho somente após o commit
            carrinho.limpar();
            // 7. confirmação (Post/Redirect/Get evita pedido duplicado ao atualizar a página)
            response.sendRedirect(request.getContextPath() + "/pedidos?id=" + idPedido + "&novo=1");
        } catch (DAOException e) {
            // rollback já foi feito no DAO; o carrinho é preservado
            LOG.log(Level.SEVERE, "Falha ao gravar pedido do usuário " + usuario.getId(), e);
            request.setAttribute("erro", "Não foi possível concluir o pedido. Seu carrinho foi mantido; tente novamente.");
            CheckoutServlet.prepararView(request, carrinho);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.getRequestDispatcher(CheckoutServlet.VIEW).forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Usuario usuario = usuarioLogado(request);
        String idParam = request.getParameter("id");

        if (idParam == null) {
            request.setAttribute("pedidos", pedidoDAO.listarDoUsuario(usuario.getId()));
            request.getRequestDispatcher("/WEB-INF/views/pedidos.jsp").forward(request, response);
            return;
        }

        Optional<Pedido> pedido;
        try {
            pedido = pedidoDAO.buscarDoUsuario(Integer.parseInt(idParam.trim()), usuario.getId());
        } catch (NumberFormatException e) {
            pedido = Optional.empty();
        }
        if (!pedido.isPresent()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Pedido não encontrado.");
            return;
        }
        request.setAttribute("pedido", pedido.get());
        request.setAttribute("novo", "1".equals(request.getParameter("novo")));
        request.getRequestDispatcher("/WEB-INF/views/pedido-confirmado.jsp").forward(request, response);
    }

    private Usuario usuarioLogado(HttpServletRequest request) {
        return (Usuario) request.getSession().getAttribute(AutenticacaoFilter.USUARIO_LOGADO);
    }
}
