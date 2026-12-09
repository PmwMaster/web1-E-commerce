package br.edu.ifto.web.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Controle de acesso centralizado. Mapeado no web.xml para
 * /produtos, /carrinho, /carrinho/*, /checkout e /pedidos.
 * Os recursos /, /login e /assets/* não passam por este filtro.
 */
public class AutenticacaoFilter implements Filter {

    public static final String USUARIO_LOGADO = "usuarioLogado";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(false); // não cria sessão nova
        boolean autenticado = session != null && session.getAttribute(USUARIO_LOGADO) != null;

        if (autenticado) {
            chain.doFilter(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }
}
