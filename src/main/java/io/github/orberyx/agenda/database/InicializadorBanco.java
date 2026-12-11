package io.github.orberyx.agenda.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Adaptado da Agenda de Contatos V10.0.0
 * de Roger Sarmento.
 *
 * Inclui atualizacao da estrutura do banco
 * para os novos atributos da equipe Orberyx.
 */
public class InicializadorBanco {

    private final Conexao conexao;

    public InicializadorBanco(Conexao conexao) {
        this.conexao = conexao;
    }

    public boolean bancoExiste()
            throws SQLException {

        String sql = "SELECT SCHEMA_NAME "
                + "FROM INFORMATION_SCHEMA.SCHEMATA "
                + "WHERE SCHEMA_NAME = ?";

        try (
                Connection conn = conexao.getConexao();
                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setString(1, "dbAgenda");

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void criarBanco()
            throws SQLException {

        String sql = "CREATE DATABASE IF NOT EXISTS dbAgenda "
                + "CHARACTER SET utf8mb4 "
                + "COLLATE utf8mb4_unicode_ci";

        try (
                Connection conn = conexao.getConexao();
                Statement stmt = conn.createStatement()
        ) {

            stmt.executeUpdate(sql);
        }
    }

    public boolean prepararBanco(
            boolean autorizarCriacao
    ) throws SQLException {

        if (bancoExiste()) {
            return true;
        }

        if (!autorizarCriacao) {
            return false;
        }

        criarBanco();

        return bancoExiste();
    }

    public boolean tabelaExiste()
            throws SQLException {

        String sql = "SELECT TABLE_NAME "
                + "FROM INFORMATION_SCHEMA.TABLES "
                + "WHERE TABLE_SCHEMA = ? "
                + "AND TABLE_NAME = ? "
                + "AND TABLE_TYPE = 'BASE TABLE'";

        try (
                Connection conn = conexao.getConexao();
                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setString(1, "dbAgenda");
            stmt.setString(2, "tbContato");

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void criarTabela()
            throws SQLException {

        String sql = "CREATE TABLE IF NOT EXISTS tbContato ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "nome VARCHAR(100) NOT NULL, "
                + "cel VARCHAR(20), "
                + "email VARCHAR(100), "
                + "categoria VARCHAR(50) NOT NULL DEFAULT 'Outros', "
                + "observacoes VARCHAR(500) NOT NULL DEFAULT '', "
                + "favorito BOOLEAN NOT NULL DEFAULT FALSE"
                + ")";

        try (
                Connection conn =
                        conexao.getConexaoAgenda();

                Statement stmt = conn.createStatement()
        ) {

            stmt.executeUpdate(sql);
        }
    }

    public boolean prepararTabela(
            boolean autorizarCriacao
    ) throws SQLException {

        if (tabelaExiste()) {
            return true;
        }

        if (!autorizarCriacao) {
            return false;
        }

        criarTabela();

        return tabelaExiste();
    }

    private boolean colunaExiste(String coluna)
            throws SQLException {

        String sql = "SELECT COLUMN_NAME "
                + "FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = ? "
                + "AND TABLE_NAME = ? "
                + "AND COLUMN_NAME = ?";

        try (
                Connection conn =
                        conexao.getConexaoAgenda();

                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setString(1, "dbAgenda");
            stmt.setString(2, "tbContato");
            stmt.setString(3, coluna);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void executarAlteracao(String sql)
            throws SQLException {

        try (
                Connection conn =
                        conexao.getConexaoAgenda();

                Statement stmt = conn.createStatement()
        ) {

            stmt.executeUpdate(sql);
        }
    }

    public void atualizarEstrutura()
            throws SQLException {

        if (!colunaExiste("categoria")) {

            executarAlteracao(
                    "ALTER TABLE tbContato "
                    + "ADD COLUMN categoria VARCHAR(50) "
                    + "NOT NULL DEFAULT 'Outros'"
            );
        }

        if (!colunaExiste("observacoes")) {

            executarAlteracao(
                    "ALTER TABLE tbContato "
                    + "ADD COLUMN observacoes VARCHAR(500) "
                    + "NOT NULL DEFAULT ''"
            );
        }

        if (!colunaExiste("favorito")) {

            executarAlteracao(
                    "ALTER TABLE tbContato "
                    + "ADD COLUMN favorito BOOLEAN "
                    + "NOT NULL DEFAULT FALSE"
            );
        }
    }

    public boolean inicializar(
            boolean autorizarCriacao
    ) throws SQLException {

        if (!prepararBanco(autorizarCriacao)) {
            return false;
        }

        if (!prepararTabela(autorizarCriacao)) {
            return false;
        }

        atualizarEstrutura();

        return true;
    }
}
