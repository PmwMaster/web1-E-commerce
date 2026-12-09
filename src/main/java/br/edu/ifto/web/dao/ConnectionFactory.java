package br.edu.ifto.web.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionFactory {

    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/loja";
    private static final String DEFAULT_USER = "postgres";
    private static final String DEFAULT_PASS = "postgres";

    private static final String DB_URL = lerConfiguracao("DB_URL", DEFAULT_URL);
    private static final String DB_USER = lerConfiguracao("DB_USER", DEFAULT_USER);
    private static final String DB_PASSWORD = lerConfiguracao("DB_PASSWORD", DEFAULT_PASS);

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException ex) {
            throw new ExceptionInInitializerError("Driver PostgreSQL JDBC ausente no classpath.");
        }
    }

    private ConnectionFactory() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public static String getUrl() {
        return DB_URL;
    }

    private static String lerConfiguracao(String nome, String valorPadrao) {
        String prop = System.getProperty(nome);
        if (prop != null && !prop.trim().isEmpty()) {
            return prop.trim();
        }
        String env = System.getenv(nome);
        if (env != null && !env.trim().isEmpty()) {
            return env.trim();
        }
        return valorPadrao;
    }
}
