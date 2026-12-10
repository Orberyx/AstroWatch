package io.github.orberyx.astrowatch.ui;

import io.github.orberyx.astrowatch.auth.AuthService;
import io.github.orberyx.astrowatch.Sessao;
import io.github.orberyx.astrowatch.auth.CadastroException;
import io.github.orberyx.astrowatch.auth.ErroBancoException;

import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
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
        Button criarConta =
        Tema.botaoPrimario("Criar conta", 350, 42);

criarConta.setOnAction(ev ->
        abrirCadastro(authService, usuario, senha)
);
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
        criarConta,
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
    private static void abrirCadastro(
        AuthService authService,
        TextField usuarioLogin,
        PasswordField senhaLogin
) {

    Dialog<ButtonType> dialog = new Dialog<>();

    dialog.setTitle("AstroWatch - Cadastro");
    dialog.setHeaderText("Crie sua conta");

    if (usuarioLogin.getScene() != null) {
        dialog.initOwner(
                usuarioLogin.getScene().getWindow()
        );
    }

    ButtonType cadastrar = new ButtonType(
            "Cadastrar",
            ButtonBar.ButtonData.OK_DONE
    );

    dialog.getDialogPane().getButtonTypes().addAll(
            cadastrar,
            ButtonType.CANCEL
    );

    TextField nome = new TextField();
    TextField usuario = new TextField();

    PasswordField senha = new PasswordField();
    PasswordField confirmarSenha = new PasswordField();

    nome.setPromptText("Nome completo");
    usuario.setPromptText("Nome de usuario");
    senha.setPromptText("Minimo de 8 caracteres");
    confirmarSenha.setPromptText("Repita a senha");

    Label mensagem = new Label();

    mensagem.setWrapText(true);
    mensagem.setStyle("-fx-text-fill: #C62828;");

    VBox formulario = new VBox(
            10,
            new Label("Nome"),
            nome,
            new Label("Usuario"),
            usuario,
            new Label("Senha"),
            senha,
            new Label("Confirmar senha"),
            confirmarSenha,
            mensagem
    );

    formulario.setPadding(new Insets(15));
    formulario.setPrefWidth(350);

    dialog.getDialogPane().setContent(formulario);

    Node botaoCadastrar =
            dialog.getDialogPane().lookupButton(cadastrar);

    botaoCadastrar.addEventFilter(
            ActionEvent.ACTION,
            evento -> {

                mensagem.setText("");

                if (!senha.getText().equals(
                        confirmarSenha.getText())) {

                    mensagem.setText(
                            "As senhas nao coincidem."
                    );

                    evento.consume();
                    return;
                }

                try {

                    boolean sucesso = authService.cadastrar(
                            nome.getText(),
                            usuario.getText(),
                            senha.getText()
                    );

                    if (!sucesso) {

                        mensagem.setText(
                                "Nao foi possivel criar a conta."
                        );

                        evento.consume();
                    }

                } catch (CadastroException e) {

                    mensagem.setText(e.getMessage());
                    evento.consume();

                } catch (ErroBancoException e) {

                    mensagem.setText(
                            "Falha na conexao com o banco."
                    );

                    evento.consume();
                }
            }
    );

    boolean cadastrado = dialog.showAndWait()
            .filter(cadastrar::equals)
            .isPresent();

    senha.clear();
    confirmarSenha.clear();

    if (cadastrado) {

        usuarioLogin.setText(
                usuario.getText().trim()
        );

        senhaLogin.clear();

        Alert aviso = new Alert(
                Alert.AlertType.INFORMATION
        );

        aviso.setTitle("AstroWatch");
        aviso.setHeaderText("Cadastro realizado!");
        aviso.setContentText(
                "Sua conta foi criada. Agora faca o login."
        );

        aviso.showAndWait();

        senhaLogin.requestFocus();
    }
}
}
