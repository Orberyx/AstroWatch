package io.github.orberyx.agenda.controller;

import io.github.orberyx.agenda.dao.ContatoDAO;
import io.github.orberyx.agenda.model.Contato;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

/**
 * Adaptado do AgendaController da Agenda V10.0.0
 * de Roger Sarmento.
 *
 * Inclui validacoes e suporte as funcionalidades
 * adicionais da equipe Orberyx.
 */
public class AgendaController {

    private final ContatoDAO dao;

    public AgendaController(ContatoDAO dao) {

        this.dao = Objects.requireNonNull(dao);
    }

    // CREATE

    public boolean adicionarContato(Contato contato)
            throws SQLException {

        validarContato(contato);

        return dao.adicionar(contato);
    }

    // READ - LISTAR

    public List<Contato> listarContatos()
            throws SQLException {

        return dao.listar();
    }

    // READ - PESQUISAR POR ID

    public Contato pesquisarContatoPorId(int id)
            throws SQLException {

        validarId(id);

        return dao.buscarPorId(id);
    }

    // READ - PESQUISAR POR NOME

    public List<Contato> pesquisarContatosPorNome(
            String nome
    ) throws SQLException {

        if (nome == null || nome.trim().isEmpty()) {

            return dao.listar();
        }

        return dao.buscarPorNome(nome.trim());
    }

    // UPDATE

    public boolean atualizarContato(Contato contato)
            throws SQLException {

        validarContato(contato);
        validarId(contato.getId());

        return dao.atualizar(contato);
    }

    // DELETE

    public boolean excluirContato(int id)
            throws SQLException {

        validarId(id);

        return dao.excluir(id);
    }

    // CATEGORIAS

    public List<Contato> pesquisarPorCategoria(
            String categoria
    ) throws SQLException {

        if (categoria == null
                || categoria.trim().isEmpty()) {

            return dao.listar();
        }

        return dao.buscarPorCategoria(
                categoria.trim()
        );
    }

    // FAVORITOS

    public List<Contato> listarFavoritos()
            throws SQLException {

        return dao.listarFavoritos();
    }

    public boolean definirFavorito(
            int id,
            boolean favorito
    ) throws SQLException {

        validarId(id);

        return dao.definirFavorito(id, favorito);
    }

    // VALIDACOES

    private void validarId(int id) {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "Identificador de contato invalido."
            );
        }
    }

    private void validarContato(Contato contato) {

        if (contato == null) {

            throw new IllegalArgumentException(
                    "Contato nao informado."
            );
        }

        String nome = normalizar(contato.getNome());
        String celular = normalizar(contato.getCelular());
        String email = normalizar(contato.getEmail());
        String categoria = normalizar(contato.getCategoria());
        String observacoes = normalizar(contato.getObservacoes());

        if (nome.isEmpty() || nome.length() > 100) {

            throw new IllegalArgumentException(
                    "Informe um nome de ate 100 caracteres."
            );
        }

        if (!celular.isEmpty()) {

            String digitos = celular.replaceAll(
                    "[^0-9]", ""
            );

            if (celular.length() > 20
                    || !celular.matches("[0-9+() .-]+")
                    || digitos.length() < 8
                    || digitos.length() > 15) {

                throw new IllegalArgumentException(
                        "Informe um numero de celular valido."
                );
            }
        }

        if (!email.isEmpty()) {

            if (email.length() > 100
                    || !email.matches(
                    "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
            )) {

                throw new IllegalArgumentException(
                        "Informe um e-mail valido."
                );
            }
        }

        if (categoria.isEmpty()) {

            categoria = "Outros";
        }

        if (categoria.length() > 50) {

            throw new IllegalArgumentException(
                    "Categoria deve ter ate 50 caracteres."
            );
        }

        if (observacoes.length() > 500) {

            throw new IllegalArgumentException(
                    "Observacoes devem ter ate 500 caracteres."
            );
        }

        contato.setNome(nome);
        contato.setCelular(celular);
        contato.setEmail(email);
        contato.setCategoria(categoria);
        contato.setObservacoes(observacoes);
    }

    private String normalizar(String valor) {

        return valor == null ? "" : valor.trim();
    }
}
