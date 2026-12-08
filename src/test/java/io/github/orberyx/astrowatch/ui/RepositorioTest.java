
package io.github.orberyx.astrowatch.ui;

import io.github.orberyx.astrowatch.database.DatabaseConnection;

import java.sql.*;
import java.util.UUID;

public class RepositorioTest {

    public static void main(String[] args) throws Exception {

        String codigo = UUID.randomUUID()
                .toString().substring(0, 8);

        String id = "TESTE-UI-" + codigo;
        String usuario = "teste_ui_" + codigo;

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            try {

                int usuarioId;

                try (PreparedStatement stmt =
                             conn.prepareStatement(
                                     "INSERT INTO usuario "
                                             + "(nome, username, senha_hash) "
                                             + "VALUES (?, ?, ?)",
                                     Statement.RETURN_GENERATED_KEYS)) {

                    stmt.setString(1, "Usuario de Teste");
                    stmt.setString(2, usuario);
                    stmt.setString(3, "HASH_FICTICIO");
                    stmt.executeUpdate();

                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("ID ausente.");
                        }
                        usuarioId = rs.getInt(1);
                    }
                }

                try (PreparedStatement stmt =
                             conn.prepareStatement(
                                     "INSERT INTO asteroide "
                                             + "(id_nasa, nome, diametro_min_km, "
                                             + "diametro_max_km, "
                                             + "potencialmente_perigoso) "
                                             + "VALUES (?, 'Teste UI', "
                                             + "0.5, 1.2, FALSE)")) {

                    stmt.setString(1, id);
                    stmt.executeUpdate();
                }

                try (PreparedStatement stmt =
                             conn.prepareStatement(
                                     "INSERT INTO aproximacao "
                                             + "(asteroide_id, data_aproximacao, "
                                             + "data_aproximacao_completa) "
                                             + "VALUES (?, CURDATE(), NOW())")) {

                    stmt.setString(1, id);
                    stmt.executeUpdate();
                }

                AsteroideRepositorio repositorio =
                        new AsteroideRepositorioMySQL(usuarioId);

                boolean encontrado = false;

                for (Asteroide a :
                        repositorio.listarProximos7Dias()) {

                    if (id.equals(a.getId())) {

                        encontrado = true;

                        verificar(
                                a.getDiametroMinM() == 500,
                                "Conversao do diametro minimo"
                        );

                        verificar(
                                a.getDiametroMaxM() == 1200,
                                "Conversao do diametro maximo"
                        );
                    }
                }

                verificar(encontrado, "Consulta pelo adaptador");

                repositorio.definirFavorito(id, true);

                verificar(
                        repositorio.isFavorito(id),
                        "Adicionar favorito pelo adaptador"
                );

                repositorio.definirFavorito(id, false);

                verificar(
                        !repositorio.isFavorito(id),
                        "Remover favorito pelo adaptador"
                );

                System.out.println("TODOS OS TESTES APROVADOS!");

            } finally {

                try (PreparedStatement stmt =
                             conn.prepareStatement(
                                     "DELETE FROM asteroide "
                                             + "WHERE id_nasa = ?")) {

                    stmt.setString(1, id);
                    stmt.executeUpdate();
                }

                try (PreparedStatement stmt =
                             conn.prepareStatement(
                                     "DELETE FROM usuario "
                                             + "WHERE username = ?")) {

                    stmt.setString(1, usuario);
                    stmt.executeUpdate();
                }

                System.out.println("Dados de teste removidos.");
            }
        }
    }

    private static void verificar(
            boolean condicao, String teste) {

        if (!condicao) {
            throw new AssertionError("FALHOU: " + teste);
        }

        System.out.println("OK: " + teste);
    }
}
