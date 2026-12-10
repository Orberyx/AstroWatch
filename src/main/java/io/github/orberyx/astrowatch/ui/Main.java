package io.github.orberyx.astrowatch.ui;

import io.github.orberyx.astrowatch.Sessao;
import io.github.orberyx.astrowatch.database.DatabaseSetupDialog;
import io.github.orberyx.astrowatch.nasa.NasaApiConfig;
import io.github.orberyx.astrowatch.nasa.SincronizacaoNasaService;

import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Ponto de entrada da interface grafica.
 * Integra autenticacao, NASA e persistencia MySQL.
 */
public class Main extends Application {

    private AsteroideRepositorio repositorio;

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

        root.setStyle(
                "-fx-background-color: "
                + Tema.PRETO + ";"
        );

        conteudo = new StackPane();

        Label rodape = new Label(
                "2026 | AstroWatch"
        );

        rodape.setStyle(
                "-fx-text-fill: " + Tema.SUAVE
                + "; -fx-font-size: 12px;"
        );

        rodape.setOpacity(0.7);
        rodape.setMouseTransparent(true);

        StackPane.setAlignment(
                rodape, Pos.BOTTOM_CENTER
        );

        StackPane.setMargin(
                rodape,
                new Insets(0, 0, 14, 0)
        );

        root.getChildren().addAll(
                Tema.fundo(),
                conteudo,
                rodape
        );

        mostrarSelecao();

        stage.setTitle("AstroWatch");

        stage.setScene(
                new Scene(root, Estilo.W, Estilo.H)
        );

        stage.setResizable(false);
        stage.show();

        Platform.setImplicitExit(true);
    }

    private void mostrarSelecao() {

        Sessao.encerrar();

        repositorio = null;
        emailLogado = "";

        irPara(TelaSelecao.criar(
                this::mostrarAgenda,
                this::mostrarLogin
        ));
    }

    private void mostrarLogin() {

        irPara(TelaLogin.criar(
                this::mostrarSelecao,

                email -> {

                    emailLogado = email;

                    repositorio =
                            new AsteroideRepositorioMySQL(
                                    Sessao.getUsuarioId()
                            );

                    mostrarAbertura();
                }
        ));
    }

    private void mostrarAgenda() {

        irPara(TelaAgenda.criar(
                this::mostrarSelecao
        ));
    }

    private void mostrarAbertura() {

        irPara(TelaInicial.criar(
                this::sincronizarAsteroides
        ));
    }

    private void sincronizarAsteroides() {

        ProgressIndicator indicador =
                new ProgressIndicator();

        Label mensagem = Tema.texto(
                "Consultando dados reais da NASA...",
                18,
                Tema.TEXTO,
                true
        );

        VBox carregamento = new VBox(
                20,
                indicador,
                mensagem
        );

        carregamento.setAlignment(Pos.CENTER);

        conteudo.getChildren().setAll(
                carregamento
        );

        Task<Integer> tarefa = new Task<Integer>() {

            @Override
            protected Integer call() throws Exception {

                SincronizacaoNasaService servico =
                        new SincronizacaoNasaService(
                                NasaApiConfig.obterChave()
                        );

                return servico.sincronizarProximos7Dias();
            }
        };

        tarefa.setOnSucceeded(evento -> {

            mostrarPrincipal();
        });

        tarefa.setOnFailed(evento -> {

            Alert alerta = new Alert(
                    Alert.AlertType.ERROR
            );

            alerta.setTitle("AstroWatch");

            alerta.setHeaderText(
                    "Falha na sincronizacao"
            );

            alerta.setContentText(
                    "Nao foi possivel atualizar "
                    + "os dados da NASA. "
                    + "Verifique a internet, "
                    + "a chave da API e o MySQL."
            );

            alerta.showAndWait();

            mostrarSelecao();
        });

        Thread thread = new Thread(
                tarefa,
                "sincronizacao-nasa"
        );

        thread.setDaemon(true);
        thread.start();
    }

    private void mostrarPrincipal() {

        if (!Sessao.estaLogado()
                || repositorio == null) {

            mostrarSelecao();
            return;
        }

        irPara(TelaPrincipal.criar(
                repositorio,
                emailLogado,
                this::mostrarSelecao,
                this::mostrarDetalhe
        ));
    }

    private void mostrarDetalhe(
            Asteroide asteroide
    ) {

        irPara(TelaDetalhe.criar(
                asteroide,
                repositorio,
                this::mostrarPrincipal
        ));
    }

    private void irPara(Node nova) {

        if (conteudo.getChildren().isEmpty()) {

            conteudo.getChildren().add(nova);
            return;
        }

        Node atual =
                conteudo.getChildren().get(0);

        FadeTransition sai =
                new FadeTransition(
                        Duration.millis(180),
                        atual
                );

        sai.setToValue(0);

        sai.setOnFinished(e -> {

            nova.setOpacity(0);

            conteudo.getChildren().setAll(nova);

            FadeTransition entra =
                    new FadeTransition(
                            Duration.millis(220),
                            nova
                    );

            entra.setToValue(1);
            entra.play();
        });

        sai.play();
    }

    @Override
    public void stop() {

        Sessao.encerrar();
    }
}
