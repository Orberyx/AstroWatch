
package io.github.orberyx.astrowatch.database;

import io.github.orberyx.astrowatch.dao.FavoritoDAO;

import java.sql.*;
import java.util.UUID;

public class FavoritoDAOTest {

    public static void main(String[] args) throws Exception {

        FavoritoDAO dao = new FavoritoDAO();

        String codigo = UUID.randomUUID()
                .toString().substring(0, 8);

        String asteroideId = "TESTE-FAV-" + codigo;
        String usuario1 = "teste1_" + codigo;
        String usuario2 = "teste2_" + codigo;

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            try {

                int id1 = criarUsuario(conn, usuario1);
                int id2 = criarUsuario(conn, usuario2);

                try (PreparedStatement stmt =
                             conn.prepareStatement(
                                     "INSERT INTO asteroide "
                                             + "(id_nasa, nome, "
                                             + "potencialmente_perigoso) "
                                             + "VALUES (?, ?, FALSE)")) {

                    stmt.setString(1, asteroideId);
                    stmt.setString(2, "Asteroide de Teste");
                    stmt.executeUpdate();
                }

                verificar(
                        !dao.isFavorito(id1, asteroideId),
                        "Estado inicial"
                );

                dao.adicionar(id1, asteroideId);

                verificar(
                        dao.isFavorito(id1, asteroideId),
                        "Adicionar favorito"
                );

                dao.adicionar(id1, asteroideId);

                verificar(
                        dao.isFavorito(id1, asteroideId),
                        "Adicionar novamente sem erro"
                );

                verificar(
                        !dao.isFavorito(id2, asteroideId),
                        "Separacao entre usuarios"
                );

                dao.definirFavorito(id2, asteroideId, true);
                dao.definirFavorito(id1, asteroideId, false);

                verificar(
                        !dao.isFavorito(id1, asteroideId),
                        "Remover favorito"
                );

                verificar(
                        dao.isFavorito(id2, asteroideId),
                        "Preservar favorito do outro usuario"
                );

                System.out.println("TODOS OS TESTES APROVADOS!");

            } finally {

                try (PreparedStatement stmt =
                             conn.prepareStatement(
                                     "DELETE FROM asteroide "
                                             + "WHERE id_nasa = ?")) {

                    stmt.setString(1, asteroideId);
                    stmt.executeUpdate();
                }

                try (PreparedStatement stmt =
                             conn.prepareStatement(
                                     "DELETE FROM usuario "
                                             + "WHERE username IN (?, ?)")) {

                    stmt.setString(1, usuario1);
                    stmt.setString(2, usuario2);
                    stmt.executeUpdate();
                }

                System.out.println("Dados de teste removidos.");
            }
        }
    }

    private static int criarUsuario(
            Connection conn, String username
    ) throws SQLException {

        String sql = "INSERT INTO usuario "
                + "(nome, username, senha_hash) "
                + "VALUES (?, ?, ?)";

        try (PreparedStatement stmt =
                     conn.prepareStatement(
                             sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, "Usuario de Teste");
            stmt.setString(2, username);
            stmt.setString(3, "HASH_FICTICIO");

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }

                throw new SQLException("ID nao encontrado.");
            }
        }
    }

    private static void verificar(
            boolean condicao, String teste
    ) {

        if (!condicao) {
            throw new AssertionError("FALHOU: " + teste);
        }

        System.out.println("OK: " + teste);
    }
}
