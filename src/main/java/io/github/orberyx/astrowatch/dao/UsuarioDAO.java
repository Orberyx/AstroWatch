package io.github.orberyx.astrowatch.dao;

import io.github.orberyx.astrowatch.auth.ErroBancoException;
import io.github.orberyx.astrowatch.database.DatabaseConnection;
import io.github.orberyx.astrowatch.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

    public boolean cadastrarUsuario(
            String nome,
            String username,
            String senhaHash
    ) throws SQLException {

        String sql = "INSERT INTO usuario "
                + "(nome, username, senha_hash) "
                + "VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nome);
            stmt.setString(2, username);
            stmt.setString(3, senhaHash);

            return stmt.executeUpdate() == 1;

        } catch (IllegalStateException e) {

            throw new ErroBancoException(
                    "Banco de dados nao configurado.", e
            );
        }
    }

    public boolean existeUsuario(String username)
            throws SQLException {

        String sql = "SELECT 1 FROM usuario WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (IllegalStateException e) {

            throw new ErroBancoException(
                    "Banco de dados nao configurado.", e
            );
        }
    }

    public String buscarSenhaHash(String username) {

        String sql = "SELECT senha_hash FROM usuario WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("senha_hash");
                }

                return null;
            }

        } catch (SQLException | IllegalStateException e) {

            throw new ErroBancoException(
                    "Falha ao consultar a senha do usuario.", e
            );
        }
    }

    public Usuario buscarUsuario(String username) {

        String sql = "SELECT id, nome, username "
                + "FROM usuario WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    return new Usuario(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getString("username")
                    );
                }

                return null;
            }

        } catch (SQLException | IllegalStateException e) {

            throw new ErroBancoException(
                    "Falha ao consultar o usuario.", e
            );
        }
    }
}
