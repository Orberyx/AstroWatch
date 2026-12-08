package io.github.orberyx.astrowatch.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;

import java.util.function.Consumer;

/**
 * Tela principal: menu lateral (perfil e navegacao) e, ao lado, a visao escolhida
 * (Painel ou lista de Asteroides/Favoritos).
 */
final class TelaPrincipal {

    private enum Tela { PAINEL, LISTA }

    // lembra a visao ao voltar da tela de detalhes
    private static Tela telaAtual = Tela.LISTA;

    private static final String[] ROTULOS = { "Painel", "Asteroides", "Favoritos" };
    private static final String[] ICONES = { "▦", "☄", "★" };

    private TelaPrincipal() { }

    static Node criar(final AsteroideRepositorio repo, String email, Runnable sair,
                      final Consumer<Asteroide> abrirDetalhe) {
        final boolean compacto = Estilo.W < 1200;
        final double larguraMenu = compacto ? 190 : 210;

        final StackPane area = new StackPane();
        final HBox[] itens = new HBox[3];
        final Runnable[] mostrar = new Runnable[1];

        final Runnable atualizarNav = () -> marcarNav(itens, indiceAtivo());
        mostrar[0] = () -> {
            Node visao;
            if (telaAtual == Tela.PAINEL) {
                visao = PainelResumo.criar(repo, abrirDetalhe);
            } else {
                visao = PainelLista.criar(repo, abrirDetalhe, atualizarNav);
            }
            area.getChildren().setAll(visao);
            atualizarNav.run();
        };

        // ---------- navegacao ----------
        VBox nav = new VBox(6);
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            HBox item = itemNav(ICONES[i], ROTULOS[i]);
            item.setOnMouseClicked(e -> {
                if (idx == 0) {
                    telaAtual = Tela.PAINEL;
                } else {
                    telaAtual = Tela.LISTA;
                    PainelLista.filtro = (idx == 2) ? PainelLista.Filtro.FAVORITOS : PainelLista.Filtro.TODOS;
                }
                mostrar[0].run();
            });
            itens[i] = item;
            nav.getChildren().add(item);
        }

        // ---------- perfil ----------
        String nome = nomeDe(email);
        Circle anel = new Circle(30);
        anel.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(Tema.LARANJA)), new Stop(1, Color.web(Tema.MARROM))));
        StackPane avatar = new StackPane(anel,
                Tema.texto(nome.substring(0, 1).toUpperCase(), 24, "white", true));
        Label nomeL = Tema.texto(nome, 15, Tema.TEXTO, true);
        nomeL.setMaxWidth(larguraMenu - 40);
        Label emailL = Tema.texto(email == null ? "" : email, 11, Tema.SUAVE, false);
        emailL.setMaxWidth(larguraMenu - 40);
        VBox perfil = new VBox(6, avatar, nomeL, emailL);
        perfil.setAlignment(Pos.CENTER);

        // ---------- sair ----------
        HBox itemSair = itemNav("↩", "Sair");
        itemSair.setOnMouseClicked(e -> sair.run());

        Region espaco = new Region();
        VBox.setVgrow(espaco, Priority.ALWAYS);

        VBox menu = new VBox(22, Tema.marca(), perfil, nav, espaco, itemSair);
        menu.setPadding(new Insets(22, 14, 16, 14));
        menu.setStyle(Tema.PAINEL);
        menu.setPrefWidth(larguraMenu);
        menu.setMinWidth(larguraMenu);
        menu.setMaxWidth(larguraMenu);

        HBox raiz = new HBox(18, menu, area);
        HBox.setHgrow(area, Priority.ALWAYS);
        area.setMinWidth(0);
        raiz.setPadding(new Insets(22, 24, 46, 24));

        mostrar[0].run();
        return raiz;
    }

    // =====================================================================
    // Menu
    // =====================================================================

    private static int indiceAtivo() {
        if (telaAtual == Tela.PAINEL) {
            return 0;
        }
        return PainelLista.filtro == PainelLista.Filtro.FAVORITOS ? 2 : 1;
    }

    private static void marcarNav(HBox[] itens, int ativo) {
        for (int i = 0; i < itens.length; i++) {
            boolean on = (i == ativo);
            itens[i].setUserData(Boolean.valueOf(on));
            estilizarItem(itens[i], on, false);
        }
    }

    private static HBox itemNav(String icone, String rotulo) {
        Label ic = new Label(icone);
        ic.setMinWidth(20);
        Label tx = new Label(rotulo);
        final HBox item = new HBox(12, ic, tx);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(11, 16, 11, 16));
        estilizarItem(item, false, false);
        item.setOnMouseEntered(e -> {
            if (!Boolean.TRUE.equals(item.getUserData())) {
                estilizarItem(item, false, true);
            }
        });
        item.setOnMouseExited(e -> {
            if (!Boolean.TRUE.equals(item.getUserData())) {
                estilizarItem(item, false, false);
            }
        });
        return item;
    }

    private static void estilizarItem(HBox item, boolean ativo, boolean hover) {
        String fundo = ativo ? "rgba(255,109,41,0.18)" : (hover ? "rgba(255,255,255,0.07)" : "transparent");
        item.setStyle("-fx-background-color: " + fundo + "; -fx-background-radius: 14; -fx-cursor: hand;");
        Label ic = (Label) item.getChildren().get(0);
        Label tx = (Label) item.getChildren().get(1);
        ic.setStyle("-fx-text-fill: " + (ativo ? Tema.LARANJA : Tema.SUAVE) + "; -fx-font-size: 16px;");
        tx.setStyle("-fx-text-fill: " + (ativo ? Tema.TEXTO : Tema.SUAVE) + "; -fx-font-size: 14px;"
                + (ativo ? " -fx-font-weight: bold;" : ""));
    }

    /** "maria.silva@x.com" -> "Maria Silva". */
    private static String nomeDe(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Explorador";
        }
        String base = email.trim();
        int arroba = base.indexOf('@');
        if (arroba > 0) {
            base = base.substring(0, arroba);
        }
        base = base.replace('.', ' ').replace('_', ' ').replace('-', ' ').trim();
        if (base.isEmpty()) {
            return "Explorador";
        }
        StringBuilder sb = new StringBuilder();
        for (String parte : base.split("\\s+")) {
            if (parte.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(parte.charAt(0)));
            sb.append(parte.substring(1));
        }
        return sb.toString();
    }
}
