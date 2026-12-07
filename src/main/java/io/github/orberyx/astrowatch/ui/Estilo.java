package io.github.orberyx.astrowatch.ui;

import java.util.Random;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;

/**
 * Visual compartilhado por todas as telas (ceu estrelado, cores, componentes).
 * Java 8 / JavaFX 8.
 */
final class Estilo {

    static final double W = 1000;
    static final double H = 640;

    static final Color ROXO = Color.web("#b03fb0");
    static final Color AZUL = Color.web("#3b4de0");
    static final Color DOURADO = Color.web("#f0c060");

    static final String BORDA_DEGRADE =
            "linear-gradient(to right, #3b4de0, #b03fb0, #f0c060)";

    private Estilo() { }

    // ------------------------------------------------------------------
    // Efeitos e paints
    // ------------------------------------------------------------------
    static DropShadow brilho(Color cor, double raio) {
        return new DropShadow(BlurType.GAUSSIAN, cor, raio, 0.35, 0, 0);
    }

    static LinearGradient degrade() {
        return new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, AZUL), new Stop(0.5, ROXO), new Stop(1, DOURADO));
    }

    // ------------------------------------------------------------------
    // Componentes
    // ------------------------------------------------------------------
    static HBox titulo(String texto, double tamanho) {
        Text t = new Text(texto);
        t.setFont(Font.font("Arial", FontWeight.BOLD, tamanho));
        t.setFill(Color.web("#e2e2e8"));
        t.setEffect(brilho(Color.rgb(176, 63, 176, 0.55), 18));

        Text ponto = new Text(".");
        ponto.setFont(Font.font("Arial", FontWeight.BOLD, tamanho));
        ponto.setFill(ROXO);
        ponto.setEffect(brilho(ROXO, 14));

        HBox box = new HBox();
        box.getChildren().addAll(t, ponto);
        box.setAlignment(Pos.BASELINE_LEFT);
        return box;
    }

    static Label marca() {
        Label l = new Label("\u2726 ASTROWATCH");
        l.setStyle("-fx-text-fill: #b9a4e6; -fx-font-size: 13px; -fx-font-weight: bold;");
        l.setEffect(brilho(Color.rgb(185, 164, 230, 0.6), 10));
        return l;
    }

    static Label rotulo(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 13px;");
        return l;
    }

    static void campo(final TextField campo) {
        campo.setPrefSize(350, 54);
        campo.setStyle("-fx-background-color: #111111;"
                + "-fx-background-radius: 14;"
                + "-fx-border-radius: 14;"
                + "-fx-border-width: 1.5;"
                + "-fx-border-color: " + BORDA_DEGRADE + ";"
                + "-fx-text-fill: white;"
                + "-fx-font-size: 15px;"
                + "-fx-padding: 0 14 0 14;");
        campo.focusedProperty().addListener((obs, antes, foco) ->
                campo.setEffect(foco ? brilho(Color.rgb(176, 63, 176, 0.8), 14) : null));
    }

    static Button botao(String texto, double largura, double altura) {
        final Button b = new Button(texto);
        b.setPrefSize(largura, altura);
        final String normal =
                "-fx-background-color: linear-gradient(to bottom right, #3d4db7, #b03fa8, #e0a860);"
                + "-fx-background-radius: 14; -fx-text-fill: #e6e6e6;"
                + "-fx-font-size: 20px; -fx-font-weight: bold; -fx-cursor: hand;";
        final String hover =
                "-fx-background-color: linear-gradient(to bottom right, #4d5fd0, #c44fc0, #f0b870);"
                + "-fx-background-radius: 14; -fx-text-fill: white;"
                + "-fx-font-size: 20px; -fx-font-weight: bold; -fx-cursor: hand;";
        b.setStyle(normal);
        b.setEffect(brilho(Color.rgb(176, 63, 176, 0.45), 16));
        b.setOnMouseEntered(e -> {
            b.setStyle(hover);
            b.setEffect(brilho(Color.rgb(224, 168, 96, 0.75), 24));
        });
        b.setOnMouseExited(e -> {
            b.setStyle(normal);
            b.setEffect(brilho(Color.rgb(176, 63, 176, 0.45), 16));
        });
        return b;
    }

    static Button botaoVoltar() {
        Button b = new Button("\u2190 Voltar");
        b.setStyle("-fx-background-color: transparent; -fx-text-fill: #cfc3ee;"
                + "-fx-font-size: 14px; -fx-cursor: hand;");
        b.setOnMouseEntered(e -> b.setUnderline(true));
        b.setOnMouseExited(e -> b.setUnderline(false));
        return b;
    }

    static Polygon estrela(double raioExterno, double raioInterno) {
        Polygon p = new Polygon();
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? raioExterno : raioInterno;
            double ang = Math.PI / 5 * i - Math.PI / 2;
            p.getPoints().addAll(r * Math.cos(ang), r * Math.sin(ang));
        }
        return p;
    }

    // ------------------------------------------------------------------
    // Ceu: nebulosas, estrelas piscando, estrelas brilhantes e cadentes
    // ------------------------------------------------------------------
    static Pane criarCeu() {
        Random rnd = new Random();
        Pane ceu = new Pane();
        ceu.setPrefSize(W, H);
        ceu.setMinSize(W, H);
        ceu.setMaxSize(W, H);
        ceu.setMouseTransparent(true);

        // x, y, raio, r, g, b, alpha
        double[][] nebulas = {
            {140, 110, 280, 120, 60, 160, 0.20},
            {820, 140, 340, 176, 63, 176, 0.28},
            {520, 340, 320, 90, 70, 200, 0.20},
            {200, 560, 300, 60, 70, 190, 0.20},
            {900, 560, 300, 224, 150, 90, 0.14}
        };
        for (double[] n : nebulas) {
            Circle c = new Circle(n[0], n[1], n[2]);
            c.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.rgb((int) n[3], (int) n[4], (int) n[5], n[6])),
                    new Stop(1, Color.rgb((int) n[3], (int) n[4], (int) n[5], 0.0))));
            ceu.getChildren().add(c);
        }

        // Estrelas pequenas
        for (int i = 0; i < 220; i++) {
            Circle s = new Circle(rnd.nextDouble() * W, rnd.nextDouble() * H,
                    0.4 + rnd.nextDouble() * 1.2);
            s.setFill(rnd.nextInt(6) == 0 ? Color.web("#ffd9a0") : Color.WHITE);
            s.setOpacity(0.3 + rnd.nextDouble() * 0.7);
            ceu.getChildren().add(s);
            piscar(s, rnd, 0.15);
        }

        // Estrelas grandes com brilho
        Color[] tons = {Color.web("#ffffff"), Color.web("#cdd6ff"), Color.web("#ffe0b0"), Color.web("#e8c8ff")};
        for (int i = 0; i < 14; i++) {
            Color cor = tons[rnd.nextInt(tons.length)];
            Circle s = new Circle(rnd.nextDouble() * W, rnd.nextDouble() * H,
                    1.6 + rnd.nextDouble() * 1.0);
            s.setFill(cor);
            s.setEffect(brilho(cor, 10));
            ceu.getChildren().add(s);
            piscar(s, rnd, 0.4);
        }

        // Estrelas cadentes
        ceu.getChildren().add(cadente(720, 90, 3.5));
        ceu.getChildren().add(cadente(300, 40, 8));

        return ceu;
    }

    private static void piscar(Circle estrela, Random rnd, double minimo) {
        FadeTransition f = new FadeTransition(
                Duration.seconds(1.5 + rnd.nextDouble() * 3.5), estrela);
        f.setFromValue(minimo);
        f.setToValue(1.0);
        f.setAutoReverse(true);
        f.setCycleCount(Animation.INDEFINITE);
        f.setDelay(Duration.seconds(rnd.nextDouble() * 3));
        f.play();
    }

    private static Line cadente(double x, double y, double pausaSegundos) {
        Line l = new Line(0, 0, -70, -70);
        l.setStroke(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 255, 255, 0.0)),
                new Stop(1, Color.WHITE)));
        l.setStrokeWidth(1.7);
        l.setEffect(brilho(Color.WHITE, 6));
        l.setLayoutX(x);
        l.setLayoutY(y);
        l.setOpacity(0);

        TranslateTransition mover = new TranslateTransition(Duration.seconds(1.1), l);
        mover.setFromX(0);
        mover.setFromY(0);
        mover.setByX(260);
        mover.setByY(260);

        FadeTransition apagar = new FadeTransition(Duration.seconds(1.1), l);
        apagar.setFromValue(1.0);
        apagar.setToValue(0.0);

        SequentialTransition ciclo = new SequentialTransition(
                new PauseTransition(Duration.seconds(pausaSegundos)),
                new ParallelTransition(mover, apagar));
        ciclo.setCycleCount(Animation.INDEFINITE);
        ciclo.play();
        return l;
    }
}
