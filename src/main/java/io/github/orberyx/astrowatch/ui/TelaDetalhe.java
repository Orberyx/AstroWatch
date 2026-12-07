package io.github.orberyx.astrowatch.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;

/** Tela com todas as informacoes de um asteroide. */
final class TelaDetalhe {

    private TelaDetalhe() { }

    static Node criar(final Asteroide a, final AsteroideRepositorio repo, Runnable voltar) {
        // ---------- titulo ----------
        Label titulo = Tema.texto(a.getNome(), 32, Tema.TEXTO, true);
        Label idNasa = Tema.texto("ID NASA: " + a.getId(), 13, Tema.SUAVE, false);
        Label classe = Tema.badge(a.isPerigoso() ? "POTENCIALMENTE PERIGOSO" : "SEM RISCO CONHECIDO",
                a.isPerigoso() ? Tema.PERIGO : Tema.SUAVE);

        HBox linhaTitulo = new HBox(14, titulo, classe);
        linhaTitulo.setAlignment(Pos.CENTER_LEFT);
        VBox nomes = new VBox(4, linhaTitulo, idNasa);
        HBox.setHgrow(nomes, Priority.ALWAYS);

        // ---------- favorito ----------
        final Button favorito = new Button();
        atualizarFavorito(favorito, repo.isFavorito(a.getId()));
        favorito.setOnAction(ev -> {
            boolean novo = !repo.isFavorito(a.getId());
            repo.definirFavorito(a.getId(), novo);
            atualizarFavorito(favorito, novo);
        });

        HBox topoCard = new HBox(12, nomes, favorito);
        topoCard.setAlignment(Pos.CENTER_LEFT);

        // ---------- informacoes ----------
        LocalDateTime agora = LocalDateTime.now();
        double velKmS = a.getVelocidadeKmH() / 3600.0;
        double luas = a.getDistanciaKm() / Formato.DISTANCIA_LUNAR_KM;

        GridPane grade = new GridPane();
        grade.setHgap(14);
        grade.setVgap(14);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        grade.getColumnConstraints().addAll(c1, c2);

        grade.add(caixa("Data e hora da aproximação", Formato.dataHora(a.getDataHora()),
                Formato.contagem(a.getDataHora(), agora)), 0, 0);
        grade.add(caixa("Velocidade relativa", Formato.velocidade(a.getVelocidadeKmH()),
                Formato.decimal(velKmS, 2) + " km/s"), 1, 0);
        grade.add(caixa("Distância da Terra", Formato.distancia(a.getDistanciaKm()),
                Formato.decimal(luas, 1) + "× a distância até a Lua"), 0, 1);
        grade.add(caixa("Diâmetro estimado",
                Formato.diametro(a.getDiametroMinM(), a.getDiametroMaxM()),
                "média de " + Formato.inteiro(a.getDiametroMedioM()) + " m"), 1, 1);
        grade.add(caixa("Magnitude absoluta (H)", Formato.decimal(a.getMagnitudeAbsoluta(), 2),
                "quanto menor, maior e mais brilhante"), 0, 2);
        grade.add(caixa("Classificação",
                a.isPerigoso() ? "Potencialmente perigoso" : "Sem risco conhecido",
                "perigoso = passa a menos de 0,05 UA e tem mais de ~140 m"), 1, 2);

        // link da NASA em campo somente leitura (da para selecionar e copiar)
        TextField link = new TextField(a.getNasaUrl() == null ? "" : a.getNasaUrl());
        Tema.campo(link);
        link.setEditable(false);
        link.setPrefHeight(38);
        link.setMinHeight(38);
        VBox blocoLink = new VBox(6, Tema.rotulo("Página na NASA (JPL)"), link);

        VBox card = new VBox(20, topoCard, grade, blocoLink);
        card.setMaxWidth(780);
        card.setPadding(new Insets(28, 32, 28, 32));
        card.setStyle(Tema.PAINEL);

        VBox miolo = new VBox(18, Tema.marca(), card);
        miolo.setAlignment(Pos.TOP_CENTER);
        miolo.setPadding(new Insets(24, 30, 56, 30));
        miolo.setMaxWidth(880);

        StackPane centro = new StackPane(miolo);
        StackPane.setAlignment(miolo, Pos.TOP_CENTER);

        ScrollPane rolagem = new ScrollPane(centro);
        Tema.rolagemTransparente(rolagem);

        Button bVoltar = Tema.botaoVoltar();
        bVoltar.setOnAction(ev -> voltar.run());
        StackPane.setAlignment(bVoltar, Pos.TOP_LEFT);
        StackPane.setMargin(bVoltar, new Insets(22, 0, 0, 26));

        return new StackPane(rolagem, bVoltar);
    }

    private static void atualizarFavorito(Button b, boolean fav) {
        b.setText(fav ? "★ Favorito" : "☆ Favoritar");
        String base = "-fx-background-radius: 20; -fx-border-radius: 20; -fx-border-width: 1;"
                + "-fx-padding: 8 18 8 18; -fx-font-size: 14px; -fx-cursor: hand;"
                + "-fx-focus-color: transparent; -fx-faint-focus-color: transparent;";
        if (fav) {
            b.setStyle(base + "-fx-background-color: " + Tema.LARANJA + "; -fx-border-color: " + Tema.LARANJA
                    + "; -fx-text-fill: " + Tema.PRETO + "; -fx-font-weight: bold;");
        } else {
            b.setStyle(base + "-fx-background-color: transparent;"
                    + "-fx-border-color: rgba(255,255,255,0.30); -fx-text-fill: " + Tema.TEXTO + ";");
        }
    }

    private static VBox caixa(String rotulo, String valor, String nota) {
        Label v = Tema.texto(valor, 19, Tema.TEXTO, true);
        v.setWrapText(true);
        Label n = Tema.texto(nota, 12, Tema.SUAVE, false);
        n.setWrapText(true);
        VBox b = new VBox(4, Tema.texto(rotulo, 12, Tema.SUAVE, false), v, n);
        b.setPadding(new Insets(14, 16, 14, 16));
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle(Tema.CARTAO);
        return b;
    }
}
