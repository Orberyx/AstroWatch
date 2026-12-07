package io.github.orberyx.astrowatch.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Paleta e pecas visuais compartilhadas por todas as telas.
 * Paleta: laranja #FF6D29, marrom #453027, preto #161316, cinza #BABABA, branco.
 */
final class Tema {

    static final String LARANJA = "#FF6D29";
    static final String LARANJA_CLARO = "#FF8A55";
    static final String MARROM = "#453027";
    static final String PRETO = "#161316";
    static final String CINZA = "#BABABA";
    /** Branco levemente quente (cansa menos a vista que #FFFFFF puro). */
    static final String TEXTO = "#F4F0ED";
    static final String SUAVE = CINZA;
    /** Vermelho discreto, so para "perigoso". */
    static final String PERIGO = "#FF5C5C";

    /** Painel grande (menu lateral, painel da direita): vidro fosco. */
    static final String PAINEL =
            "-fx-background-color: rgba(255,255,255,0.05);"
            + "-fx-background-radius: 24; -fx-border-radius: 24;"
            + "-fx-border-width: 1; -fx-border-color: rgba(255,255,255,0.13);";

    /** Cartao medio (numeros, grafico, destaque, caixas de detalhe). */
    static final String CARTAO =
            "-fx-background-color: rgba(255,255,255,0.05);"
            + "-fx-background-radius: 18; -fx-border-radius: 18;"
            + "-fx-border-width: 1; -fx-border-color: rgba(255,255,255,0.12);";

    private Tema() { }

    // =====================================================================
    // Fundo
    // =====================================================================

    /** Fundo da aplicacao: marrom escuro com um brilho laranja a esquerda. */
    static Region fundo() {
        Region r = new Region();
        r.setMouseTransparent(true);
        r.setStyle("-fx-background-color: "
                + "linear-gradient(to bottom, #1d110b 0%, #2a160e 55%, #1b100a 100%),"
                + "radial-gradient(center 0% 50%, radius 60%, "
                + "rgba(255,109,41,0.50) 0%, rgba(255,109,41,0.16) 55%, rgba(255,109,41,0.0) 100%);");
        return r;
    }

    // =====================================================================
    // Textos e etiquetas
    // =====================================================================

    static Label texto(String t, int tamanho, String cor, boolean negrito) {
        Label l = new Label(t);
        l.setStyle("-fx-text-fill: " + cor + "; -fx-font-size: " + tamanho + "px;"
                + (negrito ? " -fx-font-weight: bold;" : ""));
        return l;
    }

    /** Rotulo pequeno acima de um campo. */
    static Label rotulo(String t) {
        return texto(t, 13, SUAVE, false);
    }

    static Label badge(String texto, String cor) {
        Label l = new Label(texto);
        l.setStyle("-fx-text-fill: " + cor + "; -fx-font-size: 10px; -fx-font-weight: bold;"
                + "-fx-padding: 2 9 2 9; -fx-background-radius: 10; -fx-border-radius: 10;"
                + "-fx-background-color: rgba(255,255,255,0.04); -fx-border-color: " + cor + ";");
        return l;
    }

    /** Chip simples clicavel (ordenar, filtros avancados...). */
    static Label chip(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-text-fill: " + SUAVE + "; -fx-font-size: 12px;"
                + "-fx-background-color: rgba(255,255,255,0.06); -fx-background-radius: 16;"
                + "-fx-border-radius: 16; -fx-border-color: rgba(255,255,255,0.14);"
                + "-fx-padding: 7 14 7 14; -fx-cursor: hand;");
        return l;
    }

    /** Marca do app: icone do cometa + nome. */
    static HBox marca() {
        Pane logo = Logo.cometa(34);
        VBox nomes = new VBox(0, texto("ASTROWATCH", 16, TEXTO, true), texto("Orberyx", 11, SUAVE, false));
        HBox h = new HBox(10, logo, nomes);
        h.setAlignment(Pos.CENTER_LEFT);
        h.setMaxWidth(Region.USE_PREF_SIZE);
        return h;
    }

    // =====================================================================
    // Botoes e campos
    // =====================================================================

    /** Botao principal (laranja, texto escuro). */
    static Button botaoPrimario(String texto, double largura, double altura) {
        final Button b = new Button(texto);
        b.setPrefSize(largura, altura);
        b.setMinSize(largura, altura);
        b.setMaxSize(largura, altura);
        final String normal = "-fx-background-color: " + LARANJA + "; -fx-text-fill: " + PRETO + ";"
                + "-fx-font-weight: bold; -fx-font-size: 15px; -fx-background-radius: 14; -fx-cursor: hand;";
        final String hover = normal.replace(LARANJA, LARANJA_CLARO);
        b.setStyle(normal);
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited(e -> b.setStyle(normal));
        return b;
    }

    /** Botao "Voltar" discreto, no canto da tela. */
    static Button botaoVoltar() {
        final Button b = new Button("← Voltar");
        final String normal = "-fx-background-color: rgba(255,255,255,0.06); -fx-text-fill: " + SUAVE + ";"
                + "-fx-font-size: 13px; -fx-background-radius: 18; -fx-border-radius: 18;"
                + "-fx-border-color: rgba(255,255,255,0.14); -fx-padding: 7 16 7 16; -fx-cursor: hand;";
        final String hover = normal.replace(SUAVE, LARANJA);
        b.setStyle(normal);
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited(e -> b.setStyle(normal));
        return b;
    }

    /** Campo de texto escuro; a borda fica laranja quando esta em foco. */
    static void campo(final TextField f) {
        final String normal = "-fx-background-color: rgba(255,255,255,0.07); -fx-text-fill: " + TEXTO + ";"
                + "-fx-prompt-text-fill: #8f8782; -fx-background-radius: 14; -fx-border-radius: 14;"
                + "-fx-border-width: 1; -fx-border-color: rgba(255,255,255,0.16);"
                + "-fx-padding: 0 16 0 16; -fx-font-size: 14px; -fx-highlight-fill: " + LARANJA + ";";
        final String foco = normal.replace("rgba(255,255,255,0.16)", LARANJA);
        f.setStyle(normal);
        f.setPrefHeight(46);
        f.setMinHeight(46);
        f.focusedProperty().addListener((o, antes, agora) -> f.setStyle(agora ? foco : normal));
    }

    /** Estilo dos botoes do controle segmentado (Todos | Hoje | ...). */
    static String segmento(boolean selecionado) {
        String base = "-fx-background-radius: 18; -fx-border-radius: 18; -fx-border-width: 1;"
                + "-fx-padding: 6 13 6 13; -fx-font-size: 12px; -fx-cursor: hand;"
                + "-fx-focus-color: transparent; -fx-faint-focus-color: transparent;";
        if (selecionado) {
            return base + "-fx-background-color: " + LARANJA + "; -fx-border-color: " + LARANJA
                    + "; -fx-text-fill: " + PRETO + "; -fx-font-weight: bold;";
        }
        return base + "-fx-background-color: transparent; -fx-border-color: transparent;"
                + "-fx-text-fill: " + SUAVE + ";";
    }

    /** Estilo dos chips selecionaveis (filtro de tamanho). */
    static String chipSelecionavel(boolean selecionado) {
        String base = "-fx-background-radius: 14; -fx-border-radius: 14; -fx-border-width: 1;"
                + "-fx-padding: 4 11 4 11; -fx-font-size: 11px; -fx-cursor: hand;"
                + "-fx-focus-color: transparent; -fx-faint-focus-color: transparent;";
        if (selecionado) {
            return base + "-fx-background-color: " + LARANJA + "; -fx-border-color: " + LARANJA
                    + "; -fx-text-fill: " + PRETO + "; -fx-font-weight: bold;";
        }
        return base + "-fx-background-color: rgba(255,255,255,0.05);"
                + "-fx-border-color: rgba(255,255,255,0.18); -fx-text-fill: " + SUAVE + ";";
    }

    static void rolagemTransparente(ScrollPane sp) {
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setStyle("-fx-base: #2a1c15; -fx-background: transparent; -fx-background-color: transparent;");
    }
}
