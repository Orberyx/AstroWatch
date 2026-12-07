package io.github.orberyx.astrowatch.ui;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.StrokeLineCap;

/**
 * Icone da logo do AstroWatch (cometa laranja + lua amarela + estrelas),
 * desenhado com formas do JavaFX. Nao precisa de arquivo de imagem.
 * As estrelas recebem userData "estrela" para a animacao poder faze-las brilhar.
 */
final class Logo {

    private Logo() { }

    /** Icone dentro de um quadrado de tam x tam pixels. */
    static Pane cometa(double tam) {
        double s = tam / 400.0;
        Pane p = new Pane();
        p.setMinSize(tam, tam);
        p.setPrefSize(tam, tam);
        p.setMaxSize(tam, tam);

        Color laranja = Color.web("#f0541e");
        Color amarelo = Color.web("#f9c316");
        Color amareloEscuro = Color.web("#cfa113");
        Color cratera = Color.web("#f58a1f");
        Color cinza = Color.web("#a6a6a6");

        // disco cinza ao fundo
        p.getChildren().add(circulo(190, 220, 112, cinza, s));

        // caudas (diagonais de 45 graus, indo para cima e para a direita)
        p.getChildren().add(barra(135, 265, 330, 70, 58, laranja, s));
        p.getChildren().add(barra(180, 290, 340, 130, 46, laranja, s));

        // riscos amarelos dentro e fora das caudas
        p.getChildren().add(barra(205, 200, 238, 167, 9, amarelo, s));
        p.getChildren().add(barra(255, 150, 282, 123, 9, amarelo, s));
        p.getChildren().add(barra(215, 255, 248, 222, 9, amarelo, s));
        p.getChildren().add(barra(275, 195, 305, 165, 9, amarelo, s));
        p.getChildren().add(barra(325, 175, 350, 150, 8, amarelo, s));
        p.getChildren().add(barra(225, 140, 250, 115, 8, laranja, s));
        p.getChildren().add(barra(300, 220, 325, 195, 8, laranja, s));

        // cabeca do cometa (lua com crateras)
        p.getChildren().add(circulo(135, 265, 74, laranja, s));
        p.getChildren().add(circulo(135, 265, 56, amareloEscuro, s));
        p.getChildren().add(circulo(128, 267, 51, amarelo, s));
        p.getChildren().add(circulo(108, 262, 10, cratera, s));
        p.getChildren().add(circulo(152, 240, 12, cratera, s));
        p.getChildren().add(circulo(136, 272, 16, cratera, s));
        p.getChildren().add(circulo(158, 290, 11, cratera, s));
        p.getChildren().add(circulo(112, 240, 5, cratera, s));
        p.getChildren().add(circulo(120, 292, 6, cratera, s));

        // estrelas
        p.getChildren().add(brilho(95, 105, 44, s));
        p.getChildren().add(brilho(45, 190, 28, s));
        return p;
    }

    private static Circle circulo(double cx, double cy, double r, Color cor, double s) {
        return new Circle(cx * s, cy * s, r * s, cor);
    }

    private static Line barra(double x1, double y1, double x2, double y2, double largura,
                              Color cor, double s) {
        Line l = new Line(x1 * s, y1 * s, x2 * s, y2 * s);
        l.setStroke(cor);
        l.setStrokeWidth(largura * s);
        l.setStrokeLineCap(StrokeLineCap.ROUND);
        return l;
    }

    /** Estrela de quatro pontas. */
    private static Polygon brilho(double cx, double cy, double raio, double s) {
        double r = raio * 0.22;
        Polygon p = new Polygon(
                cx, cy - raio, cx + r, cy - r, cx + raio, cy, cx + r, cy + r,
                cx, cy + raio, cx - r, cy + r, cx - raio, cy, cx - r, cy - r);
        for (int i = 0; i < p.getPoints().size(); i++) {
            p.getPoints().set(i, p.getPoints().get(i) * s);
        }
        p.setFill(Color.web("#f9c316"));
        p.setUserData("estrela");
        return p;
    }
}
