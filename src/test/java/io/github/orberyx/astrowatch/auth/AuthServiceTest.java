package io.github.orberyx.astrowatch.auth;

import io.github.orberyx.astrowatch.Sessao;
import io.github.orberyx.astrowatch.dao.UsuarioDAO;
import io.github.orberyx.astrowatch.model.Usuario;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class AuthServiceTest {

    private static class DaoFalso extends UsuarioDAO {

        final Map<String, String> hashes = new HashMap<>();

        final Map<String, Usuario> usuarios = new HashMap<>();

        boolean bancoForaDoAr = false;
        int proximoId = 1;

        private void verificarBanco() throws SQLException {

            if (bancoForaDoAr) {
                throw new SQLException("Banco indisponivel.");
            }
        }

        @Override
        public boolean existeUsuario(String username)
                throws SQLException {

            verificarBanco();

            return usuarios.containsKey(username);
        }

        @Override
        public boolean cadastrarUsuario(
                String nome,
                String username,
                String senhaHash
        ) throws SQLException {

            verificarBanco();

            if (usuarios.containsKey(username)) {

                throw new SQLException(
                        "Usuario duplicado",
                        "23000",
                        1062
                );
            }

            Usuario usuario = new Usuario(
                    proximoId++,
                    nome,
                    username
            );

            hashes.put(username, senhaHash);
            usuarios.put(username, usuario);

            return true;
        }

        @Override
        public String buscarSenhaHash(String username) {

            if (bancoForaDoAr) {

                throw new ErroBancoException(
                        "Banco indisponivel.",
                        new SQLException()
                );
            }

            return hashes.get(username);
        }

        @Override
        public Usuario buscarUsuario(String username) {

            if (bancoForaDoAr) {

                throw new ErroBancoException(
                        "Banco indisponivel.",
                        new SQLException()
                );
            }

            return usuarios.get(username);
        }
    }

    private DaoFalso dao;
    private AuthService auth;

    @Before
    public void preparar() {

        Sessao.encerrar();

        dao = new DaoFalso();

        auth = new AuthService(dao);
    }

    @After
    public void limpar() {
        Sessao.encerrar();
    }

    private void cadastrarUsuarioTeste()
            throws CadastroException {

        auth.cadastrar(
                "Usuario Teste",
                "usuario_teste",
                "senha123"
        );
    }

    @Test
    public void cadastroValidoArmazenaHash()
            throws CadastroException {

        assertTrue(auth.cadastrar(
                "Usuario Teste",
                "usuario_teste",
                "senha123"
        ));

        String hash = dao.hashes.get("usuario_teste");

        assertNotNull(hash);
        assertNotEquals("senha123", hash);
        assertTrue(BCrypt.checkpw("senha123", hash));
    }

    @Test
    public void cadastroRejeitaDadosInvalidos() {

        String[][] dados = {

                {"", "usuario", "senha123"},
                {"Nome", "ab", "senha123"},
                {"Nome", "com espaco", "senha123"},
                {"Nome", "usuario", "123"},
                {null, "usuario", "senha123"},
                {"Nome", null, "senha123"},
                {"Nome", "usuario", null}
        };

        for (String[] campos : dados) {

            try {

                auth.cadastrar(
                        campos[0],
                        campos[1],
                        campos[2]
                );

                fail("Cadastro invalido foi aceito.");

            } catch (CadastroException esperado) {
                // Comportamento esperado.
            }
        }

        assertTrue(dao.usuarios.isEmpty());
    }

    @Test(expected = CadastroException.class)
    public void cadastroRejeitaUsuarioDuplicado()
            throws CadastroException {

        cadastrarUsuarioTeste();
        cadastrarUsuarioTeste();
    }

    @Test
    public void loginCorretoIniciaSessao()
            throws CadastroException {

        cadastrarUsuarioTeste();

        assertTrue(auth.login(
                "usuario_teste",
                "senha123"
        ));

        assertTrue(Sessao.estaLogado());

        assertEquals(
                "usuario_teste",
                Sessao.getUsuario().getUsername()
        );
    }

    @Test
    public void loginComSenhaIncorretaFalha()
            throws CadastroException {

        cadastrarUsuarioTeste();

        assertFalse(auth.login(
                "usuario_teste",
                "senhaErrada"
        ));

        assertFalse(Sessao.estaLogado());
    }

    @Test
    public void loginComUsuarioInexistenteFalha() {

        assertFalse(auth.login(
                "inexistente",
                "senha123"
        ));

        assertFalse(Sessao.estaLogado());
    }

    @Test
    public void loginComCamposVaziosFalha() {

        assertFalse(auth.login("", "senha123"));
        assertFalse(auth.login("   ", "senha123"));
        assertFalse(auth.login("usuario", ""));
        assertFalse(auth.login(null, null));
    }

    @Test
    public void logoutEncerraSessao()
            throws CadastroException {

        cadastrarUsuarioTeste();

        assertTrue(auth.login(
                "usuario_teste",
                "senha123"
        ));

        auth.logout();

        assertFalse(Sessao.estaLogado());
        assertNull(Sessao.getUsuario());
    }

    @Test(expected = IllegalStateException.class)
    public void consultaIdSemSessaoLancaExcecao() {

        Sessao.getUsuarioId();
    }

    @Test(expected = ErroBancoException.class)
    public void loginComBancoIndisponivelLancaExcecao() {

        dao.bancoForaDoAr = true;

        auth.login("usuario_teste", "senha123");
    }

    @Test(expected = ErroBancoException.class)
    public void cadastroComBancoIndisponivelLancaExcecao()
            throws CadastroException {

        dao.bancoForaDoAr = true;

        cadastrarUsuarioTeste();
    }

    @Test
    public void loginInvalidoLimpaSessaoAnterior()
            throws CadastroException {

        cadastrarUsuarioTeste();

        assertTrue(auth.login(
                "usuario_teste",
                "senha123"
        ));

        assertFalse(auth.login(
                "usuario_teste",
                "senhaErrada"
        ));

        assertFalse(Sessao.estaLogado());
    }

    @Test
    public void loginNormalizaNomeDeUsuario()
            throws CadastroException {

        cadastrarUsuarioTeste();

        assertTrue(auth.login(
                "  usuario_teste  ",
                "senha123"
        ));
    }

    @Test
    public void sessaoRetornaIdDoUsuario()
            throws CadastroException {

        cadastrarUsuarioTeste();

        assertTrue(auth.login(
                "usuario_teste",
                "senha123"
        ));

        assertEquals(1, Sessao.getUsuarioId());
    }

    @Test(expected = NullPointerException.class)
    public void sessaoRejeitaUsuarioNulo() {

        Sessao.iniciar(null);
    }
}
