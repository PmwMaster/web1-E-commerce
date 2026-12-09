package br.edu.ifto.web.dao;

import br.edu.ifto.web.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UsuarioDAO {

    private static final String QUERY_LOGIN =
        "SELECT id, nome, email, ativo FROM usuario WHERE LOWER(email) = LOWER(?) AND senha = ? AND ativo = TRUE";

    public Optional<Usuario> autenticar(String email, String senha) {
        if (email == null || senha == null) {
            return Optional.empty();
        }
        String emailLimpo = email.trim();
        if (emailLimpo.isEmpty() || senha.isEmpty()) {
            return Optional.empty();
        }

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(QUERY_LOGIN)) {

            ps.setString(1, emailLimpo);
            ps.setString(2, senha);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(construirUsuario(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DAOException("Falha ao consultar credenciais do usuário.", ex);
        }
    }

    private Usuario construirUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setAtivo(rs.getBoolean("ativo"));
        return u;
    }
}
