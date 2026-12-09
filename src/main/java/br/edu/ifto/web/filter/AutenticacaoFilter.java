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

public class AutenticacaoFilter implements Filter {

    public static final String USUARIO_LOGADO = "usuarioLogado";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpReq = (HttpServletRequest) req;
        HttpServletResponse httpRes = (HttpServletResponse) res;

        HttpSession sessao = httpReq.getSession(false);
        if (sessao != null && sessao.getAttribute(USUARIO_LOGADO) != null) {
            chain.doFilter(httpReq, httpRes);
        } else {
            httpRes.sendRedirect(httpReq.getContextPath() + "/login");
        }
    }
}
