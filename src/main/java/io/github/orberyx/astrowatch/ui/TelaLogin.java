package io.github.orberyx.astrowatch.ui;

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

    private TelaLogin() { }

    /**
     * @param voltar   chamado ao clicar em voltar
     * @param aoEntrar chamado quando o login for aceito, com o email digitado
     *                 (toca a animacao da logo e abre o painel principal)
     */
    static Node criar(Runnable voltar, final Consumer<String> aoEntrar) {
        StackPane raiz = new StackPane();

        // Formulario
        final TextField email = new TextField();
        final PasswordField senha = new PasswordField();
        Tema.campo(email);
        Tema.campo(senha);
        email.setPromptText("seu@email.com");
        senha.setPromptText("Sua senha");

        final Label mensagem = Tema.texto("", 13, Tema.PERIGO, false);

        Button entrar = Tema.botaoPrimario("Entrar", 350, 52);

        Runnable acao = () -> {
            String e = email.getText() == null ? "" : email.getText().trim();
            String s = senha.getText() == null ? "" : senha.getText();
            if (e.isEmpty() || s.isEmpty()) {
                mensagem.setText("Preencha email e senha.");
            } else if (e.indexOf('@') < 0) {
                mensagem.setText("Digite um email válido.");
            } else {
                // TODO: validar no banco / servico de autenticacao (AuthService do time).
                // Quando a validacao existir, so chame aoEntrar.accept(...) se o login for valido.
                mensagem.setText("");
                aoEntrar.accept(e);
            }
        };
        entrar.setOnAction(ev -> acao.run());
        email.setOnAction(ev -> acao.run());
        senha.setOnAction(ev -> acao.run());

        VBox form = new VBox(8);
        form.setPrefWidth(350);
        form.setMaxSize(350, VBox.USE_PREF_SIZE);
        form.setAlignment(Pos.TOP_LEFT);

        Label titulo = Tema.texto("Faça seu login", 38, Tema.TEXTO, true);
        VBox.setMargin(titulo, new Insets(22, 0, 24, 0));
        VBox.setMargin(senha, new Insets(0, 0, 14, 0));
        VBox.setMargin(entrar, new Insets(10, 0, 0, 0));

        form.getChildren().addAll(
                Tema.marca(), titulo,
                Tema.rotulo("Email"), email,
                Tema.rotulo("Senha"), senha,
                entrar, mensagem);
        StackPane.setAlignment(form, Pos.CENTER_LEFT);
        StackPane.setMargin(form, new Insets(0, 0, 20, 100));
        raiz.getChildren().add(form);

        // Logo grande do outro lado (so se a janela for larga o bastante)
        if (Estilo.W >= 1000) {
            Pane logo = Logo.cometa(300);
            logo.setMouseTransparent(true);
            StackPane.setAlignment(logo, Pos.CENTER_RIGHT);
            StackPane.setMargin(logo, new Insets(0, 130, 0, 0));
            raiz.getChildren().add(logo);
        }

        // Botao voltar
        Button bVoltar = Tema.botaoVoltar();
        bVoltar.setOnAction(ev -> voltar.run());
        StackPane.setAlignment(bVoltar, Pos.TOP_LEFT);
        StackPane.setMargin(bVoltar, new Insets(22, 0, 0, 26));
        raiz.getChildren().add(bVoltar);
        return raiz;
    }
}
