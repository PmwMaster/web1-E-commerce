package br.edu.ifto.web.servlet;

import br.edu.ifto.web.model.Carrinho;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    static final String CHECKOUT_JSP = "/WEB-INF/views/checkout.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Carrinho carrinho = CarrinhoSessao.obter(request);
        if (carrinho.isVazio()) {
            response.sendRedirect(request.getContextPath() + "/carrinho");
            return;
        }

        preencherAtributos(request, carrinho);
        request.getRequestDispatcher(CHECKOUT_JSP).forward(request, response);
    }

    static void preencherAtributos(HttpServletRequest request, Carrinho carrinho) {
        request.setAttribute("itens", carrinho.getItens());
        request.setAttribute("quantidadeTotal", carrinho.getQuantidadeTotal());
        request.setAttribute("valorTotal", carrinho.getValorTotal());
    }
}
