package io.github.orberyx.astrowatch.ui;

import io.github.orberyx.astrowatch.auth.AuthService;
import io.github.orberyx.astrowatch.Sessao;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/** Tela de login da AstroWatch. */
final class TelaLogin {

    private TelaLogin() {
    }

    static Node criar(
            Runnable voltar,
            final Consumer<String> aoEntrar
    ) {

        final AuthService authService = new AuthService();

        StackPane raiz = new StackPane();

        // Formulario
        final TextField usuario = new TextField();
        final PasswordField senha = new PasswordField();

        Tema.campo(usuario);
        Tema.campo(senha);

        usuario.setPromptText("Nome de usuario");
        senha.setPromptText("Sua senha");

        final Label mensagem =
                Tema.texto("", 13, Tema.PERIGO, false);

        mensagem.setWrapText(true);

        Button entrar =
                Tema.botaoPrimario("Entrar", 350, 52);

        Runnable acao = () -> {

            String u = usuario.getText() == null
                    ? "" : usuario.getText().trim();

            String s = senha.getText() == null
                    ? "" : senha.getText();

            if (u.isEmpty() || s.isEmpty()) {

                mensagem.setText(
                        "Preencha usuario e senha."
                );

                return;
            }

            boolean autenticado;

            try {

                autenticado = authService.login(u, s);

            } catch (RuntimeException ex) {

                mensagem.setText(
                        "Nao foi possivel realizar o login."
                );

                senha.clear();

                return;
            }

            if (autenticado) {

                mensagem.setText("");
                senha.clear();

                aoEntrar.accept(
                        Sessao.getUsuario().getUsername()
                );

            } else {

                mensagem.setText(
                        "Usuario ou senha invalidos."
                );

                senha.clear();
            }
        };

        entrar.setOnAction(ev -> acao.run());
        usuario.setOnAction(ev -> acao.run());
        senha.setOnAction(ev -> acao.run());

        VBox form = new VBox(8);

        form.setPrefWidth(350);
        form.setMaxSize(350, VBox.USE_PREF_SIZE);
        form.setAlignment(Pos.TOP_LEFT);

        Label titulo = Tema.texto(
                "Faça seu login",
                38,
                Tema.TEXTO,
                true
        );

        VBox.setMargin(
                titulo,
                new Insets(22, 0, 24, 0)
        );

        VBox.setMargin(
                senha,
                new Insets(0, 0, 14, 0)
        );

        VBox.setMargin(
                entrar,
                new Insets(10, 0, 0, 0)
        );

        form.getChildren().addAll(
                Tema.marca(),
                titulo,
                Tema.rotulo("Usuario"),
                usuario,
                Tema.rotulo("Senha"),
                senha,
                entrar,
                mensagem
        );

        StackPane.setAlignment(
                form,
                Pos.CENTER_LEFT
        );

        StackPane.setMargin(
                form,
                new Insets(0, 0, 20, 100)
        );

        raiz.getChildren().add(form);

        // Logo
        if (Estilo.W >= 1000) {

            Pane logo = Logo.cometa(300);

            logo.setMouseTransparent(true);

            StackPane.setAlignment(
                    logo,
                    Pos.CENTER_RIGHT
            );

            StackPane.setMargin(
                    logo,
                    new Insets(0, 130, 0, 0)
            );

            raiz.getChildren().add(logo);
        }

        // Botao voltar
        Button bVoltar = Tema.botaoVoltar();

        bVoltar.setOnAction(ev -> voltar.run());

        StackPane.setAlignment(
                bVoltar,
                Pos.TOP_LEFT
        );

        StackPane.setMargin(
                bVoltar,
                new Insets(22, 0, 0, 26)
        );

        raiz.getChildren().add(bVoltar);

        return raiz;
    }
}
