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

@WebServlet("/pedidos")
public class PedidoServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(PedidoServlet.class.getName());

    private final PedidoDAO pedidoDAO = new PedidoDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Usuario usuario = obterUsuario(request);
        Carrinho carrinho = CarrinhoSessao.obter(request);

        if (carrinho.isVazio()) {
            response.sendRedirect(request.getContextPath() + "/carrinho");
            return;
        }

        Pedido pedido = Pedido.doCarrinho(usuario, carrinho);
        try {
            int pedidoId = pedidoDAO.salvar(pedido);
            carrinho.limpar();
            response.sendRedirect(request.getContextPath() + "/pedidos?id=" + pedidoId + "&novo=1");
        } catch (DAOException ex) {
            LOGGER.log(Level.SEVERE, "Erro ao finalizar pedido do usuário " + usuario.getId(), ex);
            request.setAttribute("erro", "Não foi possível concluir o pedido. Seu carrinho foi mantido; tente novamente.");
            CheckoutServlet.preencherAtributos(request, carrinho);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.getRequestDispatcher(CheckoutServlet.CHECKOUT_JSP).forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Usuario usuario = obterUsuario(request);
        String idParam = request.getParameter("id");

        if (idParam == null) {
            request.setAttribute("pedidos", pedidoDAO.listarDoUsuario(usuario.getId()));
            request.getRequestDispatcher("/WEB-INF/views/pedidos.jsp").forward(request, response);
            return;
        }

        Optional<Pedido> encontrado = buscarPedidoPorParam(idParam, usuario.getId());
        if (!encontrado.isPresent()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Pedido não encontrado.");
            return;
        }

        request.setAttribute("pedido", encontrado.get());
        request.setAttribute("novo", "1".equals(request.getParameter("novo")));
        request.getRequestDispatcher("/WEB-INF/views/pedido-confirmado.jsp").forward(request, response);
    }

    private Optional<Pedido> buscarPedidoPorParam(String idParam, int usuarioId) {
        try {
            int id = Integer.parseInt(idParam.trim());
            return pedidoDAO.buscarDoUsuario(id, usuarioId);
        } catch (NumberFormatException ex) {
            return Optional.empty();
        }
    }

    private Usuario obterUsuario(HttpServletRequest request) {
        return (Usuario) request.getSession(false).getAttribute(AutenticacaoFilter.USUARIO_LOGADO);
    }
}
