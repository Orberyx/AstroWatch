package io.github.orberyx.astrowatch.ui;
import io.github.orberyx.astrowatch.Sessao;
import javafx.application.Platform;
import io.github.orberyx.astrowatch.database.DatabaseSetupDialog;
import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Ponto de entrada. Mantem o fundo fixo e troca as telas por cima.
 * Fluxo: selecao -> login -> abertura animada da logo -> painel -> detalhes.
 * Java 8 / JavaFX 8.
 */
public class Main extends Application {

    /**
     * Fonte dos dados das telas. Hoje usa dados de exemplo.
     * Quando o time terminar o DAO, troque SO esta linha:
     *     new AsteroideRepositorioMock()  ->  new AsteroideDAO()
     * (a classe AsteroideDAO precisa implementar AsteroideRepositorio)
     */
    private final AsteroideRepositorio repositorio = new AsteroideRepositorioMock();

    /** Email de quem fez login (aparece no perfil do menu lateral). */
    private String emailLogado = "";

    private StackPane conteudo;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        Platform.setImplicitExit(false);

        if (!DatabaseSetupDialog.preparar()) {
            Platform.exit();
            return;
        }
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: " + Tema.PRETO + ";");

        conteudo = new StackPane();

        Label rodape = new Label("2026 | AstroWatch");
        rodape.setStyle("-fx-text-fill: " + Tema.SUAVE + "; -fx-font-size: 12px;");
        rodape.setOpacity(0.7);
        rodape.setMouseTransparent(true);
        StackPane.setAlignment(rodape, Pos.BOTTOM_CENTER);
        StackPane.setMargin(rodape, new Insets(0, 0, 14, 0));

        root.getChildren().addAll(Tema.fundo(), conteudo, rodape);

        irPara(TelaSelecao.criar(this::mostrarAgenda, this::mostrarLogin));

        stage.setTitle("AstroWatch");
        stage.setScene(new Scene(root, Estilo.W, Estilo.H));
        stage.setResizable(false);
        stage.show();
        Platform.setImplicitExit(true);
    }

    private void mostrarSelecao() {

    Sessao.encerrar();

    emailLogado = "";

    irPara(TelaSelecao.criar(
        this::mostrarAgenda,
        this::mostrarLogin
    ));
}

    private void mostrarLogin() {
        // voltar -> selecao | login ok -> animacao da logo -> painel principal
        irPara(TelaLogin.criar(this::mostrarSelecao, email -> {
            emailLogado = email;
            mostrarAbertura();
        }));
    }

    private void mostrarAgenda() {
        irPara(TelaAgenda.criar(this::mostrarSelecao));
    }

    /** Animacao da logo que toca assim que o login e aceito. */
    private void mostrarAbertura() {
        irPara(TelaInicial.criar(this::mostrarPrincipal));
    }

    private void mostrarPrincipal() {
        // sair -> volta para a selecao | clicar em asteroide -> detalhes
        irPara(TelaPrincipal.criar(repositorio, emailLogado, this::mostrarSelecao, this::mostrarDetalhe));
    }

    private void mostrarDetalhe(Asteroide asteroide) {
        irPara(TelaDetalhe.criar(asteroide, repositorio, this::mostrarPrincipal));
    }

    /** Troca a tela com um fade suave. */
    private void irPara(Node nova) {
        if (conteudo.getChildren().isEmpty()) {
            conteudo.getChildren().add(nova);
            return;
        }
        Node atual = conteudo.getChildren().get(0);
        FadeTransition sai = new FadeTransition(Duration.millis(180), atual);
        sai.setToValue(0);
        sai.setOnFinished(e -> {
            nova.setOpacity(0);
            conteudo.getChildren().setAll(nova);
            FadeTransition entra = new FadeTransition(Duration.millis(220), nova);
            entra.setToValue(1);
            entra.play();
        });
        sai.play();
    }
}
