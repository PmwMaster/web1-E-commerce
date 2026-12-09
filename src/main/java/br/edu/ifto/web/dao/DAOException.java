package br.edu.ifto.web.dao;

/**
 * Erro de acesso a dados. Envolve a SQLException para que os Servlets
 * não dependam de detalhes do JDBC.
 */
public class DAOException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DAOException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
