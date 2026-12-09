package br.edu.ifto.web.servlet;

import br.edu.ifto.web.model.Carrinho;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * GET /checkout → mostra cliente (da sessão), itens, subtotais e total
 * para o usuário confirmar o pedido. Protegido pelo AutenticacaoFilter.
 */
@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    static final String VIEW = "/WEB-INF/views/checkout.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Carrinho carrinho = CarrinhoSessao.obter(request);
        if (carrinho.isVazio()) {
            response.sendRedirect(request.getContextPath() + "/carrinho");
            return;
        }
        prepararView(request, carrinho);
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    /** Também usado pelo PedidoServlet para reexibir o checkout em caso de erro. */
    static void prepararView(HttpServletRequest request, Carrinho carrinho) {
        request.setAttribute("itens", carrinho.getItens());
        request.setAttribute("quantidadeTotal", carrinho.getQuantidadeTotal());
        request.setAttribute("valorTotal", carrinho.getValorTotal());
    }
}
