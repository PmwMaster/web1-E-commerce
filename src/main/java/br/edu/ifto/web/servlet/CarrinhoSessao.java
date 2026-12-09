package br.edu.ifto.web.servlet;

import br.edu.ifto.web.model.Carrinho;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/** Acesso ao carrinho guardado na HttpSession (atributo "carrinho"). */
final class CarrinhoSessao {
    static final String ATRIBUTO = "carrinho";

    private CarrinhoSessao() {
    }

    /** Retorna o carrinho da sessão, criando-o se ainda não existir. */
    static Carrinho obter(HttpServletRequest request) {
        HttpSession session = request.getSession();
        Carrinho carrinho = (Carrinho) session.getAttribute(ATRIBUTO);
        if (carrinho == null) {
            carrinho = new Carrinho();
            session.setAttribute(ATRIBUTO, carrinho);
        }
        return carrinho;
    }
}
