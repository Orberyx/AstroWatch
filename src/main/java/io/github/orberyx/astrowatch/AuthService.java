package io.github.orberyx.astrowatch.auth;

import io.github.orberyx.astrowatch.dao.UsuarioDAO;
import io.github.orberyx.astrowatch.model.Usuario;
import io.github.orberyx.astrowatch.session.Sessao;
// Obs.: a jBCrypt só aceita hashes iniciados com $2a$. Se o hash no banco
// começar com $2b$ ou $2y$, use o trequinho at.favre.lib:bcrypt (0.10.2).
import org.mindrot.jbcrypt.BCrypt;

public class AuthService {

    private final UsuarioDAO usuarioDAO;

    public AuthService() {
        this.usuarioDAO = new UsuarioDAO();
    }

    public boolean login(String username, String senha) {

        if (username == null || username.trim().isEmpty()) {
            return false;
        }

        if (senha == null || senha.isEmpty()) {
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
            // hash em formato inválido no banco
            return false;
        }
    }
}
