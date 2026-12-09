package br.edu.ifto.web.servlet;

import br.edu.ifto.web.dao.ProdutoDAO;
import br.edu.ifto.web.model.Produto;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

/**
 * POST   /carrinho/itens?id=N → adiciona o produto (buscado no PostgreSQL) ao carrinho.
 * DELETE /carrinho/itens?id=N → remove o produto do carrinho.
 * Protegido pelo AutenticacaoFilter (/carrinho/*).
 */
@WebServlet("/carrinho/itens")
public class CarrinhoItemServlet extends HttpServlet {
    private final ProdutoDAO produtoDAO = new ProdutoDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Integer id = lerId(request);
        if (id == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Informe um id de produto válido.");
            return;
        }
        Optional<Produto> produto = produtoDAO.buscarAtivoPorId(id);
        if (!produto.isPresent()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Produto não encontrado.");
            return;
        }
        CarrinhoSessao.obter(request).adicionar(produto.get());
        response.sendRedirect(request.getContextPath() + "/carrinho");
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Integer id = lerId(request);
        if (id == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Id inválido.");
            return;
        }
        CarrinhoSessao.obter(request).remover(id);
        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private Integer lerId(HttpServletRequest request) {
        String valor = request.getParameter("id");
        if (valor == null) {
            return null;
        }
        try {
            return Integer.valueOf(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
