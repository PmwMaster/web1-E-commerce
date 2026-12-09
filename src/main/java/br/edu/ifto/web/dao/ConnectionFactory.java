package br.edu.ifto.web.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica de conexões JDBC com o PostgreSQL.
 *
 * <p>A configuração é lida (nesta ordem) de propriedades de sistema (-DDB_URL=...),
 * variáveis de ambiente ou dos valores padrão abaixo, que funcionam tanto no
 * GitHub Codespaces quanto com o PostgreSQL local.</p>
 *
 * <p>Cada chamada abre uma conexão nova, que deve ser fechada pelo chamador
 * (try-with-resources). Conexões nunca são guardadas em sessão ou no ServletContext.</p>
 */
public final class ConnectionFactory {

    private static final String URL = config("DB_URL", "jdbc:postgresql://localhost:5432/loja");
    private static final String USUARIO = config("DB_USER", "postgres");
    private static final String SENHA = config("DB_PASSWORD", "postgres");

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Driver JDBC do PostgreSQL não encontrado no classpath.");
        }
    }

    private ConnectionFactory() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    public static String getUrl() {
        return URL;
    }

    private static String config(String chave, String padrao) {
        String valor = System.getProperty(chave);
        if (valor == null || valor.trim().isEmpty()) {
            valor = System.getenv(chave);
        }
        return (valor == null || valor.trim().isEmpty()) ? padrao : valor.trim();
    }
}
