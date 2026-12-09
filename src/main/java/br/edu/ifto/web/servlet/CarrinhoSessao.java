package br.edu.ifto.web.servlet;

import br.edu.ifto.web.model.Carrinho;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

final class CarrinhoSessao {

    static final String ATRIBUTO = "carrinho";

    private CarrinhoSessao() {
    }

    static Carrinho obter(HttpServletRequest request) {
        HttpSession sessao = request.getSession(true);
        Carrinho carrinho = (Carrinho) sessao.getAttribute(ATRIBUTO);
        if (carrinho == null) {
            carrinho = new Carrinho();
            sessao.setAttribute(ATRIBUTO, carrinho);
        }
        return carrinho;
    }
}
