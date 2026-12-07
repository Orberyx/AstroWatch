
package io.github.orberyx.astrowatch.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String SERVER_URL =
            "jdbc:mysql://localhost:3306/";

    private static final String URL =
            "jdbc:mysql://localhost:3306/astrowatch";

    private static String USER =
            System.getenv("ASTROWATCH_DB_USER");

    private static String PASSWORD =
            System.getenv("ASTROWATCH_DB_PASSWORD");

    public static void configurarCredenciais(
            String usuario, String senha) {

        USER = usuario;
        PASSWORD = senha;
    }

    public static boolean possuiCredenciais() {

        return USER != null
                && !USER.trim().isEmpty()
                && PASSWORD != null;
    }

    private static void verificarCredenciais() {

        if (!possuiCredenciais()) {

            throw new IllegalStateException(
                    "Credenciais do banco nao configuradas."
            );
        }
    }

    public static Connection getServerConnection()
            throws SQLException {

        verificarCredenciais();

        return DriverManager.getConnection(
                SERVER_URL,
                USER,
                PASSWORD
        );
    }

    public static Connection getConnection()
            throws SQLException {

        verificarCredenciais();

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }
}
