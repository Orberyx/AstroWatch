
package io.github.orberyx.astrowatch.database;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.io.IOException;

import java.nio.charset.StandardCharsets;

public class DatabaseInitializer {

    public static void inicializar()
            throws SQLException, IOException {

        InputStream arquivo = DatabaseInitializer.class
                .getResourceAsStream("/schema.sql");

        if (arquivo == null) {
            throw new IOException(
                    "Script schema.sql não encontrado."
            );
        }

        try (
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                arquivo,
                                StandardCharsets.UTF_8
                        )
                );

                Connection connection =
                        DatabaseConnection.getServerConnection();

                Statement statement =
                        connection.createStatement()
        ) {

            StringBuilder script = new StringBuilder();
            String linha;

            while ((linha = reader.readLine()) != null) {
                script.append(linha).append("\n");
            }

            String[] comandos = script.toString().split(";");

            for (String comando : comandos) {

                if (!comando.trim().isEmpty()) {
                    statement.execute(comando.trim());
                }
            }

            System.out.println(
                    "Banco de dados inicializado com sucesso!"
            );
        }
    }
}
