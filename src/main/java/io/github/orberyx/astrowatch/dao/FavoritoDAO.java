package io.github.orberyx.astrowatch.dao;

import io.github.orberyx.astrowatch.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.HashSet;
import java.util.Set;

public class FavoritoDAO {

    public Set<String> listarIdsFavoritos(int usuarioId)
            throws SQLException {

        String sql = "SELECT asteroide_id "
                + "FROM favorito "
                + "WHERE usuario_id = ?";

        Set<String> favoritos = new HashSet<>();

        try (
                Connection conn =
                        DatabaseConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setInt(1, usuarioId);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    favoritos.add(
                            rs.getString("asteroide_id")
                    );
                }
            }
        }

        return favoritos;
    }

    public boolean isFavorito(
            int usuarioId, String asteroideId
    ) throws SQLException {

        String sql = "SELECT 1 FROM favorito "
                + "WHERE usuario_id = ? "
                + "AND asteroide_id = ?";

        try (
                Connection conn =
                        DatabaseConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setInt(1, usuarioId);
            stmt.setString(2, asteroideId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void adicionar(
            int usuarioId, String asteroideId
    ) throws SQLException {

        String sql = "INSERT INTO favorito "
                + "(usuario_id, asteroide_id) VALUES (?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "asteroide_id = VALUES(asteroide_id)";

        try (
                Connection conn =
                        DatabaseConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setInt(1, usuarioId);
            stmt.setString(2, asteroideId);

            stmt.executeUpdate();
        }
    }

    public void remover(
            int usuarioId, String asteroideId
    ) throws SQLException {

        String sql = "DELETE FROM favorito "
                + "WHERE usuario_id = ? "
                + "AND asteroide_id = ?";

        try (
                Connection conn =
                        DatabaseConnection.getConnection();

                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setInt(1, usuarioId);
            stmt.setString(2, asteroideId);

            stmt.executeUpdate();
        }
    }

    public void definirFavorito(
            int usuarioId,
            String asteroideId,
            boolean favorito
    ) throws SQLException {

        if (favorito) {
            adicionar(usuarioId, asteroideId);
        } else {
            remover(usuarioId, asteroideId);
        }
    }
}
