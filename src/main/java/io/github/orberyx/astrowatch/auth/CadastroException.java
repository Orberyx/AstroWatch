package io.github.orberyx.astrowatch.auth;

/**
 * Representa um cadastro recusado por dados
 * invalidos ou nome de usuario ja utilizado.
 */
public class CadastroException extends Exception {

    public CadastroException(String mensagem) {
        super(mensagem);
    }
}
