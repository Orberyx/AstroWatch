package io.github.orberyx.astrowatch.auth;

import io.github.orberyx.astrowatch.dao.UsuarioDAO;
import io.github.orberyx.astrowatch.model.Usuario;
import io.github.orberyx.astrowatch.Sessao;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Objects;
import java.util.regex.Pattern;

public class AuthService {

    public static final int NOME_MAX = 100;
    public static final int USERNAME_MIN = 3;
    public static final int USERNAME_MAX = 50;
    public static final int SENHA_MIN = 8;
    public static final int SENHA_MAX_BYTES = 72;

    private static final int MYSQL_DUPLICATE_ENTRY = 1062;

    private static final Pattern USERNAME_VALIDO =
            Pattern.compile("[A-Za-z0-9_.-]+");

    private final UsuarioDAO usuarioDAO;

    public AuthService() {
        this(new UsuarioDAO());
    }

    public AuthService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = Objects.requireNonNull(usuarioDAO);
    }

    public boolean cadastrar(
            String nome,
            String username,
            String senha
    ) throws CadastroException {

        nome = nome == null ? "" : nome.trim();

        username = username == null
                ? "" : username.trim();

        if (nome.isEmpty()) {

            throw new CadastroException(
                    "Informe o nome."
            );
        }

        if (nome.length() > NOME_MAX) {

            throw new CadastroException(
                    "O nome deve ter no máximo 100 caracteres."
            );
        }

        if (username.length() < USERNAME_MIN
                || username.length() > USERNAME_MAX) {

            throw new CadastroException(
                    "O usuário deve ter entre 3 e 50 caracteres."
            );
        }

        if (!USERNAME_VALIDO.matcher(username).matches()) {

            throw new CadastroException(
                    "Utilize apenas letras sem acento, "
                    + "números, pontos, hífens e sublinhados."
            );
        }

        if (senha == null || senha.length() < SENHA_MIN) {

            throw new CadastroException(
                    "A senha deve ter no mínimo 8 caracteres."
            );
        }

        if (senha.getBytes(StandardCharsets.UTF_8).length
                > SENHA_MAX_BYTES) {

            throw new CadastroException(
                    "A senha deve ter no máximo 72 bytes."
            );
        }

        try {

            if (usuarioDAO.existeUsuario(username)) {

                throw new CadastroException(
                        "Este usuário já está em uso."
                );
            }

            String senhaHash = BCrypt.hashpw(
                    senha,
                    BCrypt.gensalt(12)
            );

            return usuarioDAO.cadastrarUsuario(
                    nome,
                    username,
                    senhaHash
            );

        } catch (SQLException e) {

            if (e.getErrorCode() == MYSQL_DUPLICATE_ENTRY) {

                throw new CadastroException(
                        "Este usuário já está em uso."
                );
            }

            throw new ErroBancoException(
                    "Não foi possível realizar o cadastro.", e
            );
        }
    }

    public boolean login(String username, String senha) {

        Sessao.encerrar();

        if (username == null || senha == null) {
            return false;
        }

        username = username.trim();

        if (username.isEmpty()
                || username.length() > USERNAME_MAX) {

            return false;
        }

        if (senha.isEmpty()
                || senha.getBytes(StandardCharsets.UTF_8).length
                > SENHA_MAX_BYTES) {

            return false;
        }

        String senhaHash =
                usuarioDAO.buscarSenhaHash(username);

        if (senhaHash == null) {
            return false;
        }

        if (!verificarSenha(senha, senhaHash)) {
            return false;
        }

        Usuario usuario =
                usuarioDAO.buscarUsuario(username);

        if (usuario == null) {
            return false;
        }

        Sessao.iniciar(usuario);

        return true;
    }

    public void logout() {
        Sessao.encerrar();
    }

    private boolean verificarSenha(
            String senha,
            String hash
    ) {

        try {

            return BCrypt.checkpw(senha, hash);

        } catch (IllegalArgumentException e) {

            return false;
        }
    }
}
