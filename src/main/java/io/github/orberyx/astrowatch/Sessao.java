package io.github.orberyx.astrowatch;

import io.github.orberyx.astrowatch.model.Usuario;

import java.util.Objects;

public final class Sessao {

    private static Usuario usuarioLogado;

    private Sessao() {
    }

    public static void iniciar(Usuario usuario) {
        usuarioLogado = Objects.requireNonNull(
                usuario,
                "O usuario da sessao nao pode ser nulo."
        );
    }

    public static Usuario getUsuario() {
        return usuarioLogado;
    }

    public static boolean estaLogado() {
        return usuarioLogado != null;
    }

    public static int getUsuarioId() {

        Usuario usuario = usuarioLogado;

        if (usuario == null) {
            throw new IllegalStateException(
                    "Nenhum usuario logado."
            );
        }

        return usuario.getId();
    }

    public static void encerrar() {
        usuarioLogado = null;
    }
}
