package br.edu.ifto.web.servlet;

import br.edu.ifto.web.model.Carrinho;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Exibe (GET) e esvazia (DELETE) o carrinho da sessão. Protegido pelo AutenticacaoFilter. */
@WebServlet("/carrinho")
public class CarrinhoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Carrinho carrinho = CarrinhoSessao.obter(request);
        request.setAttribute("itens", carrinho.getItens());
        request.setAttribute("quantidadeTotal", carrinho.getQuantidadeTotal());
        request.setAttribute("valorTotal", carrinho.getValorTotal());
        request.getRequestDispatcher("/WEB-INF/views/carrinho.jsp").forward(request, response);
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) {
        CarrinhoSessao.obter(request).limpar();
        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
