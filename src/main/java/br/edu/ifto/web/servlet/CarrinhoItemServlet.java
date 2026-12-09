package br.edu.ifto.web.servlet;

import br.edu.ifto.web.dao.ProdutoDAO;
import br.edu.ifto.web.model.Produto;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

@WebServlet("/carrinho/itens")
public class CarrinhoItemServlet extends HttpServlet {

    private final ProdutoDAO produtoDAO = new ProdutoDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Integer produtoId = parseId(request.getParameter("id"));
        if (produtoId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Informe um id de produto válido.");
            return;
        }

        Optional<Produto> encontrado = produtoDAO.buscarAtivoPorId(produtoId);
        if (!encontrado.isPresent()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Produto não encontrado.");
            return;
        }

        CarrinhoSessao.obter(request).adicionar(encontrado.get());
        response.sendRedirect(request.getContextPath() + "/carrinho");
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Integer produtoId = parseId(request.getParameter("id"));
        if (produtoId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Id inválido.");
            return;
        }

        CarrinhoSessao.obter(request).remover(produtoId);
        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private Integer parseId(String param) {
        if (param == null || param.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(param.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
