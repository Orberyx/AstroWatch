package io.github.orberyx.agenda.model;

/**
 * Modelo adaptado da Agenda de Contatos V10.0.0
 * de Roger Sarmento.
 *
 * Extensoes desenvolvidas pela equipe Orberyx:
 * categoria, observacoes e favorito.
 */
public class Contato {

    private int id;
    private String nome;
    private String celular;
    private String email;

    private String categoria = "Outros";
    private String observacoes = "";
    private boolean favorito;

    public Contato() {
    }

    public Contato(
            String nome,
            String celular,
            String email
    ) {
        this.nome = nome;
        this.celular = celular;
        this.email = email;
    }

    public Contato(
            int id,
            String nome,
            String celular,
            String email
    ) {
        this(nome, celular, email);
        this.id = id;
    }

    public Contato(
            int id,
            String nome,
            String celular,
            String email,
            String categoria,
            String observacoes,
            boolean favorito
    ) {
        this(id, nome, celular, email);

        this.categoria = categoria;
        this.observacoes = observacoes;
        this.favorito = favorito;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public boolean isFavorito() {
        return favorito;
    }

    public void setFavorito(boolean favorito) {
        this.favorito = favorito;
    }

    @Override
    public String toString() {

        return "Nome: " + nome
                + "\nCelular: " + celular
                + "\nEmail: " + email
                + "\nCategoria: " + categoria
                + "\nObservacoes: " + observacoes
                + "\nFavorito: "
                + (favorito ? "Sim" : "Nao");
    }
}
