package br.edu.ifto.web.dao;

import br.edu.ifto.web.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UsuarioDAO {

    private static final String SQL_AUTENTICAR =
        "SELECT id, nome, email, ativo FROM usuario "
            + "WHERE LOWER(email) = LOWER(?) AND senha = ? AND ativo = TRUE";

    /**
     * Retorna o usuário ativo cujo e-mail e senha conferem.
     * A senha não é carregada no objeto retornado.
     */
    public Optional<Usuario> autenticar(String email, String senha) {
        if (email == null || senha == null || email.trim().isEmpty() || senha.isEmpty()) {
            return Optional.empty();
        }
        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(SQL_AUTENTICAR)) {
            stmt.setString(1, email.trim());
            stmt.setString(2, senha);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao autenticar usuário.", e);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
            rs.getInt("id"),
            rs.getString("nome"),
            rs.getString("email"),
            rs.getBoolean("ativo"));
    }
}
