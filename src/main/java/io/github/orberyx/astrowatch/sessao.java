package io.github.orberyx.astrowatch.session;

import io.github.orberyx.astrowatch.model.Usuario;

public class Sessao {

    private static Usuario usuarioLogado;

    public static void iniciar(Usuario usuario) {
        usuarioLogado = usuario;
    }

    public static Usuario getUsuario() {
        return usuarioLogado;
    }

    public static boolean estaLogado() {
        return usuarioLogado != null;
    }

    // ID do usuário autenticado, para uso nos favoritos.
    // Verificar estaLogado() antes de tudo. Não lembro se abre sem login, preciso checar isso
    public static int getUsuarioId() {
        if (usuarioLogado == null) {
            throw new IllegalStateException("Nenhum usuário logado.");
        }
        return usuarioLogado.getId();
    }

    public static void encerrar() {
        usuarioLogado = null;
    }
}
