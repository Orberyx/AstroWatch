package io.github.orberyx.astrowatch.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;

/** Tela inicial: escolher entre a Agenda de Contatos e o Login AstroWatch. */
final class TelaSelecao {

    private TelaSelecao() { }

    static Node criar(Runnable abrirAgenda, Runnable abrirLogin) {
        Label titulo = Tema.texto("O que vamos explorar?", 38, Tema.TEXTO, true);
        Label subtitulo = Tema.texto("Escolha por onde começar a sua jornada", 15, Tema.SUAVE, false);

        HBox cartoes = new HBox(28);
        cartoes.setAlignment(Pos.CENTER);
        cartoes.getChildren().addAll(
                cartao("Agenda de Contatos",
                        "Guarde e organize seus contatos em um só lugar.",
                        iconeContato(), abrirAgenda),
                cartao("AstroWatch Login",
                        "Acesse o sistema com seu email e senha.",
                        Logo.cometa(64), abrirLogin));

        VBox caixa = new VBox(12, Tema.marca(), titulo, subtitulo, cartoes);
        caixa.setAlignment(Pos.CENTER);
        caixa.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
        VBox.setMargin(titulo, new Insets(14, 0, 0, 0));
        VBox.setMargin(cartoes, new Insets(30, 0, 0, 0));
        return caixa;
    }

    private static VBox cartao(String titulo, String descricao, Node icone, Runnable acao) {
        Label t = Tema.texto(titulo, 20, Tema.TEXTO, true);

        Label d = Tema.texto(descricao, 13, Tema.SUAVE, false);
        d.setWrapText(true);
        d.setMaxWidth(220);
        d.setAlignment(Pos.CENTER);
        d.setStyle(d.getStyle() + "-fx-text-alignment: center;");

        final VBox c = new VBox(16, icone, t, d);
        c.setAlignment(Pos.CENTER);
        c.setPrefSize(280, 220);
        c.setMaxSize(280, 220);

        final String normal = "-fx-background-color: rgba(255,255,255,0.05);"
                + "-fx-background-radius: 22; -fx-border-radius: 22;"
                + "-fx-border-width: 1; -fx-border-color: rgba(255,255,255,0.14); -fx-cursor: hand;";
        final String hover = "-fx-background-color: rgba(255,109,41,0.12);"
                + "-fx-background-radius: 22; -fx-border-radius: 22;"
                + "-fx-border-width: 1.5; -fx-border-color: " + Tema.LARANJA + "; -fx-cursor: hand;";
        c.setStyle(normal);

        c.setOnMouseEntered(e -> {
            c.setStyle(hover);
            c.setTranslateY(-4);
        });
        c.setOnMouseExited(e -> {
            c.setStyle(normal);
            c.setTranslateY(0);
        });
        c.setOnMouseClicked(e -> acao.run());
        return c;
    }

    private static Node iconeContato() {
        Circle cabeca = new Circle(0, -10, 11);
        Ellipse corpo = new Ellipse(0, 20, 20, 12);
        cabeca.setFill(Color.web(Tema.LARANJA));
        corpo.setFill(Color.web(Tema.LARANJA));
        return new Group(cabeca, corpo);
    }
}
