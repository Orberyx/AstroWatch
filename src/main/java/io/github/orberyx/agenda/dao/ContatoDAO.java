package io.github.orberyx.agenda.dao;

import io.github.orberyx.agenda.database.Conexao;
import io.github.orberyx.agenda.model.Contato;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptado do ContatoDAO da Agenda V10.0.0
 * de Roger Sarmento.
 *
 * Inclui persistencia de categorias,
 * observacoes e favoritos.
 */
public class ContatoDAO {

    private final Conexao conexao;

    private static final String COLUNAS =
            "id, nome, cel, email, categoria, "
            + "observacoes, favorito";

    public ContatoDAO(Conexao conexao) {
        this.conexao = conexao;
    }

    private Connection obterConexao()
            throws SQLException {

        return conexao.getConexaoAgenda();
    }

    private Contato converter(ResultSet rs)
            throws SQLException {

        return new Contato(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("cel"),
                rs.getString("email"),
                rs.getString("categoria"),
                rs.getString("observacoes"),
                rs.getBoolean("favorito")
        );
    }

    private void preencherParametros(
            PreparedStatement stmt,
            Contato contato
    ) throws SQLException {

        stmt.setString(1, contato.getNome());
        stmt.setString(2, contato.getCelular());
        stmt.setString(3, contato.getEmail());
        stmt.setString(4, contato.getCategoria());
        stmt.setString(5, contato.getObservacoes());
        stmt.setBoolean(6, contato.isFavorito());
    }

    // CREATE

    public boolean adicionar(Contato contato)
            throws SQLException {

        String sql = "INSERT INTO tbContato "
                + "(nome, cel, email, categoria, "
                + "observacoes, favorito) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (
                Connection conn = obterConexao();
                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            preencherParametros(stmt, contato);

            return stmt.executeUpdate() > 0;
        }
    }

    // READ - LISTAR

    public List<Contato> listar()
            throws SQLException {

        String sql = "SELECT " + COLUNAS
                + " FROM tbContato "
                + "ORDER BY nome, id";

        List<Contato> contatos = new ArrayList<>();

        try (
                Connection conn = obterConexao();

                PreparedStatement stmt =
                        conn.prepareStatement(sql);

                ResultSet rs = stmt.executeQuery()
        ) {

            while (rs.next()) {

                contatos.add(converter(rs));
            }
        }

        return contatos;
    }

    // READ - BUSCAR POR ID

    public Contato buscarPorId(int id)
            throws SQLException {

        String sql = "SELECT " + COLUNAS
                + " FROM tbContato WHERE id = ?";

        try (
                Connection conn = obterConexao();
                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return converter(rs);
                }
            }
        }

        return null;
    }

    // READ - BUSCAR POR NOME

    public List<Contato> buscarPorNome(String nome)
            throws SQLException {

        String sql = "SELECT " + COLUNAS
                + " FROM tbContato "
                + "WHERE nome LIKE ? "
                + "ORDER BY nome, id";

        List<Contato> contatos = new ArrayList<>();

        try (
                Connection conn = obterConexao();
                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setString(1, "%" + nome + "%");

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    contatos.add(converter(rs));
                }
            }
        }

        return contatos;
    }

    // UPDATE

    public boolean atualizar(Contato contato)
            throws SQLException {

        String sql = "UPDATE tbContato SET "
                + "nome = ?, cel = ?, email = ?, "
                + "categoria = ?, observacoes = ?, "
                + "favorito = ? WHERE id = ?";

        try (
                Connection conn = obterConexao();
                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            preencherParametros(stmt, contato);

            stmt.setInt(7, contato.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    // DELETE

    public boolean excluir(int id)
            throws SQLException {

        String sql = "DELETE FROM tbContato "
                + "WHERE id = ?";

        try (
                Connection conn = obterConexao();
                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setInt(1, id);

            return stmt.executeUpdate() > 0;
        }
    }

    // NOVA FUNCIONALIDADE - CATEGORIAS

    public List<Contato> buscarPorCategoria(
            String categoria
    ) throws SQLException {

        String sql = "SELECT " + COLUNAS
                + " FROM tbContato "
                + "WHERE categoria = ? "
                + "ORDER BY nome, id";

        List<Contato> contatos = new ArrayList<>();

        try (
                Connection conn = obterConexao();
                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setString(1, categoria);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    contatos.add(converter(rs));
                }
            }
        }

        return contatos;
    }

    // NOVA FUNCIONALIDADE - LISTAR FAVORITOS

    public List<Contato> listarFavoritos()
            throws SQLException {

        String sql = "SELECT " + COLUNAS
                + " FROM tbContato "
                + "WHERE favorito = TRUE "
                + "ORDER BY nome, id";

        List<Contato> contatos = new ArrayList<>();

        try (
                Connection conn = obterConexao();

                PreparedStatement stmt =
                        conn.prepareStatement(sql);

                ResultSet rs = stmt.executeQuery()
        ) {

            while (rs.next()) {
                contatos.add(converter(rs));
            }
        }

        return contatos;
    }

    // NOVA FUNCIONALIDADE - ALTERAR FAVORITO

    public boolean definirFavorito(
            int id,
            boolean favorito
    ) throws SQLException {

        String sql = "UPDATE tbContato "
                + "SET favorito = ? WHERE id = ?";

        try (
                Connection conn = obterConexao();
                PreparedStatement stmt =
                        conn.prepareStatement(sql)
        ) {

            stmt.setBoolean(1, favorito);
            stmt.setInt(2, id);

            return stmt.executeUpdate() > 0;
        }
    }
}
