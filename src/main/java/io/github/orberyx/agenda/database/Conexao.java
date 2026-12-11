package io.github.orberyx.agenda.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Adaptacao da classe Conexao da Agenda V10.0.0
 * de Roger Sarmento.
 *
 * Permite configurar credenciais dinamicamente
 * e integrar a agenda ao AstroWatch.
 */
public class Conexao {

    private static final String SERVER_URL =
            "jdbc:mysql://localhost:3306/";

    private static final String AGENDA_URL =
            SERVER_URL + "dbAgenda";

    private String usuario;
    private String senha;

    public Conexao() {

        this(
                System.getenv("AGENDA_DB_USER"),
                System.getenv("AGENDA_DB_PASSWORD")
        );
    }

    public Conexao(String usuario, String senha) {

        configurarCredenciais(usuario, senha);
    }

    public void configurarCredenciais(
            String usuario,
            String senha
    ) {

        this.usuario = usuario;
        this.senha = senha;
    }

    public boolean possuiCredenciais() {

        return usuario != null
                && !usuario.trim().isEmpty()
                && senha != null;
    }

    private void verificarCredenciais() {

        if (!possuiCredenciais()) {

            throw new IllegalStateException(
                    "Credenciais do MySQL nao configuradas."
            );
        }
    }

    public Connection getConexao()
            throws SQLException {

        verificarCredenciais();

        return DriverManager.getConnection(
                SERVER_URL,
                usuario,
                senha
        );
    }

    public Connection getConexaoAgenda()
            throws SQLException {

        verificarCredenciais();

        return DriverManager.getConnection(
                AGENDA_URL,
                usuario,
                senha
        );
    }

    public boolean testarConexao() {

        if (!possuiCredenciais()) {
            return false;
        }

        try (Connection conexao = getConexao()) {

            return conexao.isValid(2);

        } catch (SQLException e) {

            return false;
        }
    }

    public void verificarVersao() {

        try (Connection conexao = getConexao()) {

            String versao = conexao.getMetaData()
                    .getDatabaseProductVersion();

            System.out.println(
                    "Versao do MySQL: " + versao
            );

        } catch (SQLException | IllegalStateException e) {

            System.out.println(
                    "Nao foi possivel verificar "
                    + "a versao do MySQL."
            );
        }
    }
}
