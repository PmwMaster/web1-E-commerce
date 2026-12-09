package br.edu.ifto.web.listener;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;
import java.util.concurrent.atomic.AtomicInteger;

public class SessaoListener implements HttpSessionListener {

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        obterContador(se.getSession().getServletContext()).incrementAndGet();
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        obterContador(se.getSession().getServletContext())
            .updateAndGet(atual -> atual > 0 ? atual - 1 : 0);
    }

    private AtomicInteger obterContador(ServletContext ctx) {
        Object attr = ctx.getAttribute(AplicacaoListener.SESSOES_ATIVAS);
        if (attr instanceof AtomicInteger) {
            return (AtomicInteger) attr;
        }
        synchronized (ctx) {
            attr = ctx.getAttribute(AplicacaoListener.SESSOES_ATIVAS);
            if (!(attr instanceof AtomicInteger)) {
                AtomicInteger novo = new AtomicInteger(0);
                ctx.setAttribute(AplicacaoListener.SESSOES_ATIVAS, novo);
                return novo;
            }
            return (AtomicInteger) attr;
        }
    }
}
