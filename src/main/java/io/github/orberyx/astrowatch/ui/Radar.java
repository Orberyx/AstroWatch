package io.github.orberyx.astrowatch.ui;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.QuadCurve;
import javafx.scene.text.Text;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * "Mapa" do painel: a Terra no centro e cada asteroide como um ponto, mais longe
 * do centro quanto maior a distancia (escala logaritmica). Os aneis marcam
 * quantas vezes a distancia da Lua (Lua, 5x, 20x, 60x). O asteroide destacado
 * ganha uma rota tracejada ate a Terra.
 */
final class Radar {

    private static final double MAX_LUAS = 60;
    private static final double[] ANEIS = { 1, 5, 20, 60 };

    private final double cx;
    private final double cy;
    private final double raio;
    private final Pane painel = new Pane();
    private final Group camada = new Group();
    private final Map<String, Circle> pontos = new HashMap<String, Circle>();
    private final Map<String, Asteroide> dados = new HashMap<String, Asteroide>();
    private final Set<String> favoritos = new HashSet<String>();
    private final QuadCurve rota = new QuadCurve();
    private String destaqueId;

    Radar(double tam) {
        cx = tam / 2;
        cy = tam / 2;
        raio = tam / 2 - 4;
        painel.setMinSize(tam, tam);
        painel.setPrefSize(tam, tam);
        painel.setMaxSize(tam, tam);

        Circle fundo = new Circle(cx, cy, raio + 2, Color.rgb(255, 255, 255, 0.03));
        fundo.setStroke(Color.rgb(255, 255, 255, 0.10));
        painel.getChildren().add(fundo);

        for (double luas : ANEIS) {
            double r = raioPara(luas);
            Circle anel = new Circle(cx, cy, r);
            anel.setFill(Color.TRANSPARENT);
            anel.setStroke(Color.rgb(255, 255, 255, luas == 1 ? 0.30 : 0.10));
            if (luas == 1) {
                anel.getStrokeDashArray().setAll(4.0, 4.0);
            }
            anel.setMouseTransparent(true);
            painel.getChildren().add(anel);

            Text t = new Text(cx + r * 0.707 - 6, cy - r * 0.707 - 2,
                    luas == 1 ? "Lua" : ((int) luas) + "×");
            t.setFill(Color.rgb(255, 255, 255, 0.35));
            t.setStyle("-fx-font-size: 9px;");
            painel.getChildren().add(t);
        }

        rota.setFill(Color.TRANSPARENT);
        rota.setStroke(Color.web("#FF6D29"));
        rota.setStrokeWidth(1.6);
        rota.getStrokeDashArray().setAll(5.0, 4.0);
        rota.setVisible(false);
        rota.setMouseTransparent(true);
        painel.getChildren().add(rota);

        painel.getChildren().add(camada);

        Circle terra = new Circle(cx, cy, 8, Color.web("#F4F0ED"));
        terra.setStroke(Color.web("#BABABA"));
        terra.setEffect(new DropShadow(14, Color.rgb(255, 109, 41, 0.60)));
        painel.getChildren().add(terra);
    }

    Node getNode() {
        return painel;
    }

    /** Redesenha os pontos com a lista atual (ja filtrada). */
    void atualizar(List<Asteroide> lista, AsteroideRepositorio repo) {
        camada.getChildren().clear();
        pontos.clear();
        dados.clear();
        favoritos.clear();
        destaqueId = null;
        rota.setVisible(false);

        for (Asteroide a : lista) {
            double luas = a.getDistanciaKm() / Formato.DISTANCIA_LUNAR_KM;
            double r = raioPara(luas);
            double ang = Math.toRadians((a.getId().hashCode() & 0x7fffffff) % 360);
            Circle c = new Circle(cx + r * Math.cos(ang), cy + r * Math.sin(ang), raioPonto(a));
            pontos.put(a.getId(), c);
            dados.put(a.getId(), a);
            if (repo.isFavorito(a.getId())) {
                favoritos.add(a.getId());
            }
            camada.getChildren().add(c);
            pintar(a.getId(), false);
        }
    }

    /** Destaca um asteroide (ou nenhum, se id for null). */
    void destacar(String id) {
        if (destaqueId != null) {
            pintar(destaqueId, false);
        }
        destaqueId = null;
        rota.setVisible(false);
        if (id == null || !pontos.containsKey(id)) {
            return;
        }
        destaqueId = id;
        pintar(id, true);
        Circle c = pontos.get(id);
        double ex = c.getCenterX();
        double ey = c.getCenterY();
        rota.setStartX(cx);
        rota.setStartY(cy);
        rota.setEndX(ex);
        rota.setEndY(ey);
        rota.setControlX((cx + ex) / 2 + (cy - ey) * 0.25);
        rota.setControlY((cy + ey) / 2 + (ex - cx) * 0.25);
        rota.setVisible(true);
    }

    private void pintar(String id, boolean destaque) {
        Circle c = pontos.get(id);
        Asteroide a = dados.get(id);
        if (c == null || a == null) {
            return;
        }
        boolean fav = favoritos.contains(id);
        if (destaque) {
            c.setFill(Color.web("#FF6D29"));
            c.setRadius(raioPonto(a) + 3);
            c.setStroke(Color.WHITE);
            c.setStrokeWidth(1.5);
            c.toFront();
        } else {
            c.setFill(a.isPerigoso() ? Color.web("#FF5C5C") : Color.rgb(186, 186, 186, 0.85));
            c.setRadius(raioPonto(a));
            c.setStroke(fav ? Color.web("#FF6D29") : Color.TRANSPARENT);
            c.setStrokeWidth(fav ? 1.5 : 0);
        }
    }

    private double raioPara(double luas) {
        double f = Math.log10(1 + Math.min(luas, MAX_LUAS)) / Math.log10(1 + MAX_LUAS);
        return 14 + f * (raio - 14);
    }

    private static double raioPonto(Asteroide a) {
        return 3 + Math.min(3, a.getDiametroMedioM() / 150.0);
    }
}
