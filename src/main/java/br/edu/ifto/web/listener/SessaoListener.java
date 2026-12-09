package br.edu.ifto.web.listener;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Mantém no ServletContext ("sessoesAtivas") a quantidade de sessões ativas.
 * Usa AtomicInteger porque sessões são criadas/destruídas por threads diferentes
 * ao mesmo tempo; incrementos com int comum poderiam se perder.
 */
public class SessaoListener implements HttpSessionListener {

    @Override
    public void sessionCreated(HttpSessionEvent evento) {
        contador(evento.getSession().getServletContext()).incrementAndGet();
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent evento) {
        contador(evento.getSession().getServletContext())
            .updateAndGet(valor -> Math.max(0, valor - 1));
    }

    private AtomicInteger contador(ServletContext contexto) {
        Object atributo = contexto.getAttribute(AplicacaoListener.SESSOES_ATIVAS);
        if (atributo instanceof AtomicInteger) {
            return (AtomicInteger) atributo;
        }
        // Proteção caso o contador ainda não exista: criação sincronizada no contexto.
        synchronized (contexto) {
            atributo = contexto.getAttribute(AplicacaoListener.SESSOES_ATIVAS);
            if (!(atributo instanceof AtomicInteger)) {
                atributo = new AtomicInteger(0);
                contexto.setAttribute(AplicacaoListener.SESSOES_ATIVAS, atributo);
            }
            return (AtomicInteger) atributo;
        }
    }
}
