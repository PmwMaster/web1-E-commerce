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

/**
 * Executado quando a aplicação sobe:
 * - registra a data/hora de inicialização em "inicioAplicacao";
 * - cria o contador "sessoesAtivas" usado pelo {@link SessaoListener};
 * - testa a conexão com o PostgreSQL.
 */
public class AplicacaoListener implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(AplicacaoListener.class.getName());

    public static final String INICIO_APLICACAO = "inicioAplicacao";
    public static final String SESSOES_ATIVAS = "sessoesAtivas";
    public static final String BANCO_DISPONIVEL = "bancoDisponivel";

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        ServletContext contexto = evento.getServletContext();
        contexto.setAttribute(INICIO_APLICACAO, new Date());
        contexto.setAttribute(SESSOES_ATIVAS, new AtomicInteger(0));
        contexto.setAttribute(BANCO_DISPONIVEL, testarConexao());
    }

    private boolean testarConexao() {
        try (Connection conexao = ConnectionFactory.getConnection()) {
            boolean valida = conexao.isValid(5);
            if (valida) {
                LOG.info("Conexão com o PostgreSQL OK: " + ConnectionFactory.getUrl());
            } else {
                LOG.severe("Conexão com o PostgreSQL inválida: " + ConnectionFactory.getUrl());
            }
            return valida;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Falha ao conectar no PostgreSQL (" + ConnectionFactory.getUrl()
                + "). Verifique se o banco está em execução.", e);
            return false;
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        LOG.info("Aplicação finalizada.");
    }
}
