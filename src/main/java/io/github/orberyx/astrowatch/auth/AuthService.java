package io.github.orberyx.astrowatch.auth;

import io.github.orberyx.astrowatch.dao.UsuarioDAO;
import io.github.orberyx.astrowatch.model.Usuario;
import io.github.orberyx.astrowatch.Sessao;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class AuthService {

    private final UsuarioDAO usuarioDAO;

    public AuthService() {
        this(new UsuarioDAO());
    }

    public AuthService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = Objects.requireNonNull(usuarioDAO);
    }

    public boolean login(String username, String senha) {

        Sessao.encerrar();

        if (username == null || senha == null) {
            return false;
        }

        username = username.trim();

        if (username.isEmpty() || username.length() > 50) {
            return false;
        }

        if (senha.isEmpty()
                || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            return false;
        }

        String senhaHash = usuarioDAO.buscarSenhaHash(username);

        if (senhaHash == null) {
            return false;
        }

        if (!verificarSenha(senha, senhaHash)) {
            return false;
        }

        Usuario usuario = usuarioDAO.buscarUsuario(username);

        if (usuario == null) {
            return false;
        }

        Sessao.iniciar(usuario);

        return true;
    }

    public void logout() {
        Sessao.encerrar();
    }

    private boolean verificarSenha(String senha, String hash) {

        try {
            return BCrypt.checkpw(senha, hash);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
