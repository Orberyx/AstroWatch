package io.github.orberyx.astrowatch.ui;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Animacao da logo, tocada assim que o login e aceito: o cometa cruza a tela,
 * o nome aparece e uma barra de carregamento enche. Dura uns 3 segundos;
 * clicar em qualquer lugar pula direto para o painel.
 */
final class TelaInicial {

    private TelaInicial() { }

    static Node criar(final Runnable aoTerminar) {
        final List<Animation> animacoes = new ArrayList<Animation>();

        // ---------- pecas ----------
        final Pane cometa = Logo.cometa(280);
        cometa.setOpacity(0);
        cometa.setTranslateX(380);
        cometa.setTranslateY(-380);
        cometa.setEffect(new DropShadow(30, Color.rgb(255, 109, 41, 0.40)));

        Label nome = Tema.texto("A S T R O W A T C H", 38, Tema.LARANJA, true);
        Label desde = Tema.texto("S I N C E   2 0 2 6", 14, Tema.SUAVE, true);
        nome.setOpacity(0);
        nome.setTranslateY(16);
        desde.setOpacity(0);

        final double larguraBarra = 260;
        Rectangle fundo = new Rectangle(larguraBarra, 4);
        fundo.setArcWidth(4);
        fundo.setArcHeight(4);
        fundo.setFill(Color.rgb(255, 255, 255, 0.12));
        final Rectangle cheio = new Rectangle(0, 4);
        cheio.setArcWidth(4);
        cheio.setArcHeight(4);
        cheio.setFill(Color.web(Tema.LARANJA));
        StackPane barra = new StackPane(fundo, cheio);
        StackPane.setAlignment(cheio, Pos.CENTER_LEFT);
        barra.setMaxSize(larguraBarra, 4);
        barra.setOpacity(0);

        VBox caixa = new VBox(10, cometa, nome, desde, barra);
        caixa.setAlignment(Pos.CENTER);
        caixa.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
        VBox.setMargin(barra, new Insets(18, 0, 0, 0));

        final StackPane raiz = new StackPane(caixa);

        // ---------- animacoes ----------
        // o cometa chega voando do canto superior direito (a cauda vem atras)
        TranslateTransition voo = new TranslateTransition(Duration.millis(1100), cometa);
        voo.setToX(0);
        voo.setToY(0);
        voo.setInterpolator(Interpolator.EASE_OUT);
        FadeTransition surge = new FadeTransition(Duration.millis(400), cometa);
        surge.setToValue(1);
        ScaleTransition cresce = new ScaleTransition(Duration.millis(1100), cometa);
        cresce.setFromX(0.5);
        cresce.setFromY(0.5);
        cresce.setToX(1);
        cresce.setToY(1);
        cresce.setInterpolator(Interpolator.EASE_OUT);
        ParallelTransition entrada = new ParallelTransition(voo, surge, cresce);

        ParallelTransition aparecerNome = new ParallelTransition(
                fade(nome, 500), subir(nome, 500));
        aparecerNome.setDelay(Duration.millis(800));
        FadeTransition aparecerDesde = fade(desde, 450);
        aparecerDesde.setDelay(Duration.millis(1200));
        FadeTransition aparecerBarra = fade(barra, 300);
        aparecerBarra.setDelay(Duration.millis(1300));

        Timeline carregar = new Timeline(new KeyFrame(Duration.millis(1200),
                new KeyValue(cheio.widthProperty(), larguraBarra)));
        carregar.setDelay(Duration.millis(1300));

        final ParallelTransition tudo = new ParallelTransition(entrada, aparecerNome,
                aparecerDesde, aparecerBarra, carregar);
        animacoes.add(tudo);

        // estrelas piscando
        int k = 0;
        for (Node n : cometa.getChildren()) {
            if ("estrela".equals(n.getUserData())) {
                FadeTransition brilho = new FadeTransition(Duration.millis(650 + 250 * k), n);
                brilho.setFromValue(1.0);
                brilho.setToValue(0.25);
                brilho.setAutoReverse(true);
                brilho.setCycleCount(Animation.INDEFINITE);
                animacoes.add(brilho);
                k++;
            }
        }

        // ---------- final (so uma vez) ----------
        final boolean[] fim = { false };
        final Runnable terminar = () -> {
            if (fim[0]) {
                return;
            }
            fim[0] = true;
            for (Animation a : animacoes) {
                a.stop();
            }
            aoTerminar.run();
        };

        final PauseTransition pausaFinal = new PauseTransition(Duration.millis(400));
        pausaFinal.setOnFinished(e -> terminar.run());
        animacoes.add(pausaFinal);
        tudo.setOnFinished(e -> pausaFinal.play());

        raiz.setOnMouseClicked(e -> terminar.run());

        for (Animation a : animacoes) {
            if (a != pausaFinal) {
                a.play();
            }
        }
        return raiz;
    }

    private static FadeTransition fade(Node n, double ms) {
        FadeTransition f = new FadeTransition(Duration.millis(ms), n);
        f.setToValue(1);
        return f;
    }

    private static TranslateTransition subir(Node n, double ms) {
        TranslateTransition t = new TranslateTransition(Duration.millis(ms), n);
        t.setToY(0);
        return t;
    }
}
