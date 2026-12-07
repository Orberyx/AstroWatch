package io.github.orberyx.astrowatch.ui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/** Visao "Painel": numeros do dia, proximo asteroide e grafico por dia. */
final class PainelResumo {

    private PainelResumo() { }

    static Node criar(AsteroideRepositorio repo, final Consumer<Asteroide> abrirDetalhe) {
        List<Asteroide> todos = new ArrayList<Asteroide>(repo.listarProximos7Dias());
        Collections.sort(todos, (x, y) -> x.getDataHora().compareTo(y.getDataHora()));

        LocalDate hoje = LocalDate.now();
        LocalDateTime agora = LocalDateTime.now();

        int qtdHoje = 0;
        int qtd7 = 0;
        int qtdPerigosos = 0;
        Asteroide proximo = null;
        for (Asteroide a : todos) {
            LocalDate dia = a.getDataHora().toLocalDate();
            if (dia.equals(hoje)) {
                qtdHoje++;
            }
            if (!dia.isBefore(hoje) && dia.isBefore(hoje.plusDays(7))) {
                qtd7++;
            }
            if (a.isPerigoso()) {
                qtdPerigosos++;
            }
            if (proximo == null && a.getDataHora().isAfter(agora)) {
                proximo = a;
            }
        }

        VBox cabecalho = new VBox(4,
                Tema.texto("Painel", 30, Tema.TEXTO, true),
                Tema.texto("Aproximações de asteroides · " + Formato.data(hoje),
                        13, Tema.SUAVE, false));

        HBox contagens = new HBox(16,
                cartaoNumero("Passam hoje", qtdHoje, Tema.LARANJA),
                cartaoNumero("Próximos 7 dias", qtd7, Tema.TEXTO),
                cartaoNumero("Perigosos", qtdPerigosos, Tema.PERIGO));
        for (Node n : contagens.getChildren()) {
            HBox.setHgrow(n, Priority.ALWAYS);
        }

        VBox destaque = cartaoDestaque(proximo, agora, abrirDetalhe);
        destaque.setPrefWidth(320);
        destaque.setMinWidth(270);

        VBox grafico = cartaoGrafico(todos, hoje);
        grafico.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(grafico, Priority.ALWAYS);

        HBox meio = new HBox(16, destaque, grafico);

        VBox miolo = new VBox(20, cabecalho, contagens, meio);
        miolo.setPadding(new Insets(4, 6, 24, 2));

        ScrollPane rolagem = new ScrollPane(miolo);
        Tema.rolagemTransparente(rolagem);
        return rolagem;
    }

    private static VBox cartaoNumero(String rotulo, int valor, String cor) {
        VBox c = new VBox(2,
                Tema.texto(rotulo, 13, Tema.SUAVE, false),
                Tema.texto(String.valueOf(valor), 42, cor, true));
        c.setPadding(new Insets(16, 20, 16, 20));
        c.setMaxWidth(Double.MAX_VALUE);
        c.setStyle(Tema.CARTAO);
        return c;
    }

    private static VBox cartaoDestaque(final Asteroide a, LocalDateTime agora,
                                       final Consumer<Asteroide> abrirDetalhe) {
        VBox c = new VBox(8);
        c.setPadding(new Insets(18, 22, 18, 22));
        c.setStyle(Tema.CARTAO);
        c.getChildren().add(Tema.texto("Próximo a passar", 13, Tema.SUAVE, false));

        if (a == null) {
            c.getChildren().add(Tema.texto("Nenhuma aproximação futura.", 14, Tema.SUAVE, false));
            return c;
        }

        c.getChildren().addAll(
                Tema.texto(a.getNome(), 26, Tema.TEXTO, true),
                Tema.texto(Formato.contagem(a.getDataHora(), agora), 18, Tema.LARANJA, true));
        if (a.isPerigoso()) {
            c.getChildren().add(Tema.badge("PERIGOSO", Tema.PERIGO));
        }
        c.getChildren().addAll(
                info("Aproximação", Formato.dataHora(a.getDataHora())),
                info("Distância", Formato.distancia(a.getDistanciaKm())),
                info("Velocidade", Formato.velocidade(a.getVelocidadeKmH())));

        Button ver = Tema.botaoPrimario("Ver detalhes", 150, 38);
        ver.setOnAction(e -> abrirDetalhe.accept(a));
        VBox.setMargin(ver, new Insets(8, 0, 0, 0));
        c.getChildren().add(ver);
        return c;
    }

    private static HBox info(String rotulo, String valor) {
        javafx.scene.control.Label r = Tema.texto(rotulo, 12, Tema.SUAVE, false);
        r.setMinWidth(86);
        return new HBox(8, r, Tema.texto(valor, 13, Tema.TEXTO, false));
    }

    private static VBox cartaoGrafico(List<Asteroide> todos, LocalDate hoje) {
        int[] porDia = new int[7];
        int maximo = 0;
        for (Asteroide a : todos) {
            long idx = ChronoUnit.DAYS.between(hoje, a.getDataHora().toLocalDate());
            if (idx >= 0 && idx < 7) {
                porDia[(int) idx]++;
            }
        }
        for (int n : porDia) {
            maximo = Math.max(maximo, n);
        }

        CategoryAxis eixoX = new CategoryAxis();
        eixoX.setStyle("-fx-tick-label-fill: " + Tema.SUAVE + ";");
        NumberAxis eixoY = new NumberAxis();
        eixoY.setStyle("-fx-tick-label-fill: " + Tema.SUAVE + ";");
        eixoY.setAutoRanging(false);
        eixoY.setLowerBound(0);
        eixoY.setUpperBound(Math.max(4, maximo + 1));
        eixoY.setTickUnit(Math.max(1, Math.ceil((maximo + 1) / 5.0)));
        eixoY.setMinorTickVisible(false);

        final BarChart<String, Number> grafico = new BarChart<String, Number>(eixoX, eixoY);
        grafico.setAnimated(false);
        grafico.setLegendVisible(false);
        grafico.setVerticalGridLinesVisible(false);
        grafico.setCategoryGap(14);
        grafico.setPrefHeight(250);
        grafico.setMinHeight(230);
        grafico.setStyle("-fx-background-color: transparent;");

        XYChart.Series<String, Number> serie = new XYChart.Series<String, Number>();
        for (int i = 0; i < 7; i++) {
            final boolean ehHoje = (i == 0);
            final int qtd = porDia[i];
            String rotulo = ehHoje ? "Hoje" : Formato.diaMes(hoje.plusDays(i));
            XYChart.Data<String, Number> ponto = new XYChart.Data<String, Number>(rotulo, qtd);
            // a barra so existe depois de entrar no grafico: ai pintamos e colocamos a dica
            ponto.nodeProperty().addListener((obs, antigo, barra) -> {
                if (barra != null) {
                    barra.setStyle("-fx-bar-fill: "
                            + (ehHoje ? Tema.LARANJA : "rgba(186,186,186,0.40)") + ";");
                    Tooltip.install(barra, new Tooltip(qtd + " asteroide(s)"));
                }
            });
            serie.getData().add(ponto);
        }
        grafico.getData().add(serie);

        // o fundo do grafico e cinza por padrao: deixa transparente quando entrar na cena
        grafico.sceneProperty().addListener((obs, antiga, cena) -> {
            if (cena != null) {
                Platform.runLater(() -> limparFundo(grafico));
            }
        });

        VBox c = new VBox(8, Tema.texto("Asteroides por dia", 14, Tema.SUAVE, false), grafico);
        c.setPadding(new Insets(16, 18, 12, 18));
        c.setStyle(Tema.CARTAO);
        return c;
    }

    private static void limparFundo(XYChart<?, ?> grafico) {
        grafico.applyCss();
        grafico.layout();
        Node fundo = grafico.lookup(".chart-plot-background");
        if (fundo != null) {
            fundo.setStyle("-fx-background-color: transparent;");
        }
        Node grade = grafico.lookup(".chart-horizontal-grid-lines");
        if (grade != null) {
            grade.setStyle("-fx-stroke: rgba(255,255,255,0.08);");
        }
    }
}
