package io.github.orberyx.agenda.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.Random;

/**
 * Identidade visual adaptada das classes
 * Estilo e Tema do AstroWatch, desenvolvidas
 * por Nivea.
 *
 * Compativel com Java 8 e JavaFX 8.
 */
public final class TemaAgenda {

    public static final double W = 1000;
    public static final double H = 640;

    public static final String AZUL = "#3b4de0";
    public static final String ROXO = "#b03fb0";
    public static final String DOURADO = "#f0c060";
    public static final String LARANJA = "#FF6D29";
    public static final String MARROM = "#453027";
    public static final String PRETO = "#161316";

    public static final String TEXTO = "#F4F0ED";
    public static final String SUAVE = "#BABABA";
    public static final String PERIGO = "#FF5C5C";

    public static final String DEGRADE =
            "linear-gradient(to right, "
            + AZUL + ", " + ROXO + ", "
            + DOURADO + ")";

    public static final String PAINEL =
            "-fx-background-color: rgba(255,255,255,0.05);"
            + "-fx-background-radius: 24;"
            + "-fx-border-radius: 24;"
            + "-fx-border-color: rgba(255,255,255,0.13);";

    public static final String CARTAO =
            "-fx-background-color: rgba(255,255,255,0.05);"
            + "-fx-background-radius: 18;"
            + "-fx-border-radius: 18;"
            + "-fx-border-color: rgba(255,255,255,0.12);";

    private TemaAgenda() {
    }

    public static StackPane fundo() {

        Region base = new Region();

        base.setStyle(
                "-fx-background-color: "
                + "linear-gradient(to bottom right, "
                + "#241529, #161316, #201522);"
        );

        Pane estrelas = new Pane();

        estrelas.setPrefSize(W, H);
        estrelas.setMouseTransparent(true);

        Random random = new Random(2026);

        for (int i = 0; i < 160; i++) {

            Circle estrela = new Circle(
                    random.nextDouble() * W,
                    random.nextDouble() * H,
                    0.4 + random.nextDouble() * 1.1
            );

            estrela.setFill(
                    i % 6 == 0
                    ? Color.web(DOURADO)
                    : Color.WHITE
            );

            estrela.setOpacity(
                    0.15 + random.nextDouble() * 0.55
            );

            estrelas.getChildren().add(estrela);
        }

        StackPane fundo = new StackPane(
                base, estrelas
        );

        fundo.setMouseTransparent(true);

        return fundo;
    }

    public static Label texto(
            String valor,
            int tamanho,
            String cor,
            boolean negrito
    ) {

        Label label = new Label(valor);

        label.setStyle(
                "-fx-text-fill: " + cor + ";"
                + "-fx-font-size: " + tamanho + "px;"
                + (negrito
                ? "-fx-font-weight: bold;"
                : "")
        );

        return label;
    }

    public static Label marca() {

        return texto(
                "\u2726 ORBERYX",
                15,
                "#b9a4e6",
                true
        );
    }

    public static Label titulo(String valor) {

        Label label = texto(
                valor, 30, TEXTO, true
        );

        label.setEffect(
                new DropShadow(
                        12,
                        Color.web(ROXO, 0.45)
                )
        );

        return label;
    }

    public static Label rotulo(String valor) {

        return texto(valor, 13, SUAVE, false);
    }

    public static Button botaoPrimario(
            String valor,
            double largura,
            double altura
    ) {

        Button botao = new Button(valor);

        botao.setPrefSize(largura, altura);

        String normal =
                "-fx-background-color: " + DEGRADE + ";"
                + "-fx-background-radius: 14;"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-font-size: 14px;"
                + "-fx-cursor: hand;";

        botao.setStyle(normal);

        botao.setOnMouseEntered(e ->
                botao.setEffect(
                        new DropShadow(
                                18,
                                Color.web(ROXO, 0.65)
                        )
                )
        );

        botao.setOnMouseExited(e ->
                botao.setEffect(null)
        );

        return botao;
    }

    public static Button botaoSecundario(
            String valor
    ) {

        Button botao = new Button(valor);

        botao.setStyle(
                "-fx-background-color: "
                + "rgba(255,255,255,0.06);"
                + "-fx-text-fill: " + TEXTO + ";"
                + "-fx-background-radius: 12;"
                + "-fx-border-radius: 12;"
                + "-fx-border-color: "
                + "rgba(255,255,255,0.15);"
                + "-fx-padding: 9 16;"
                + "-fx-cursor: hand;"
        );

        return botao;
    }

    public static Button botaoVoltar() {

        return botaoSecundario(
                "\u2190 Voltar"
        );
    }

    public static Button botaoExcluir() {

        Button botao = botaoSecundario("Excluir");

        botao.setStyle(
                botao.getStyle()
                + "-fx-text-fill: " + PERIGO + ";"
        );

        return botao;
    }

    public static void campo(TextField campo) {

        campo.setPrefHeight(42);

        campo.setStyle(
                "-fx-background-color: #111111;"
                + "-fx-background-radius: 12;"
                + "-fx-border-radius: 12;"
                + "-fx-border-color: " + DEGRADE + ";"
                + "-fx-text-fill: " + TEXTO + ";"
                + "-fx-prompt-text-fill: #95899f;"
                + "-fx-font-size: 14px;"
                + "-fx-padding: 8 14;"
        );
    }

    public static void areaTexto(TextArea area) {

        area.setWrapText(true);

        area.setStyle(
                "-fx-control-inner-background: #211b26;"
                + "-fx-background-color: #211b26;"
                + "-fx-background-radius: 12;"
                + "-fx-border-radius: 12;"
                + "-fx-border-color: " + ROXO + ";"
                + "-fx-text-fill: " + TEXTO + ";"
                + "-fx-prompt-text-fill: #95899f;"
                + "-fx-font-size: 13px;"
        );
    }

    public static void rolagem(ScrollPane painel) {

        painel.setFitToWidth(true);

        painel.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        painel.setPadding(Insets.EMPTY);

        painel.setStyle(
                "-fx-background: transparent;"
                + "-fx-background-color: transparent;"
                + "-fx-base: #241529;"
        );
    }
}
