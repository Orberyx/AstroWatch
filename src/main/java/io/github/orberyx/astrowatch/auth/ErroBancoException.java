package io.github.orberyx.astrowatch.auth;

/**
 * Representa falhas de acesso ou configuracao
 * do banco de dados.
 */
public class ErroBancoException extends RuntimeException {

    public ErroBancoException(
            String mensagem,
            Throwable causa
    ) {
        super(mensagem, causa);
    }
}
