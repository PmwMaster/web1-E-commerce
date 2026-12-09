package br.edu.ifto.web.listener;

import br.edu.ifto.web.dao.ConnectionFactory;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AplicacaoListener implements ServletContextListener {

    private static final Logger LOGGER = Logger.getLogger(AplicacaoListener.class.getName());

    public static final String INICIO_APLICACAO = "inicioAplicacao";
    public static final String SESSOES_ATIVAS = "sessoesAtivas";
    public static final String BANCO_DISPONIVEL = "bancoDisponivel";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        ctx.setAttribute(INICIO_APLICACAO, new Date());
        ctx.setAttribute(SESSOES_ATIVAS, new AtomicInteger(0));
        ctx.setAttribute(BANCO_DISPONIVEL, verificarBanco());
    }

    private boolean verificarBanco() {
        try (Connection conn = ConnectionFactory.getConnection()) {
            boolean conectado = conn.isValid(5);
            if (conectado) {
                LOGGER.info("PostgreSQL conectado com sucesso em " + ConnectionFactory.getUrl());
            } else {
                LOGGER.severe("Conexão com PostgreSQL retornou inválida: " + ConnectionFactory.getUrl());
            }
            return conectado;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Não foi possível conectar ao PostgreSQL em " + ConnectionFactory.getUrl(), ex);
            return false;
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        LOGGER.info("Aplicação encerrada.");
    }
}
