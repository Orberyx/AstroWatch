package io.github.orberyx.astrowatch.ui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * Visao "Asteroides": busca, filtros e lista de asteroides; a direita, o radar
 * (com filtros avancados escondidos ate o usuario abrir).
 */
final class PainelLista {

    enum Filtro { TODOS, HOJE, PROXIMOS, PERIGOSOS, FAVORITOS }

    private static final String[] NOMES_FILTRO = {
        "Todos", "Hoje", "Próximos", "Perigosos", "★ Favoritos"
    };
    private static final String[] ORDENS = {
        "Data", "Mais próximos", "Mais rápidos", "Maiores"
    };
    private static final String[] NOMES_TAMANHO = { "Todos", "Pequeno", "Médio", "Grande" };

    // larguras das colunas (a coluna do nome ocupa o que sobrar)
    private static final double W_ICONE = 34;
    private static final double W_DATA = 92;
    private static final double W_VEL = 96;
    private static final double W_DIST = 102;
    private static final double W_DIAM = 92;
    private static final double W_ACAO = 44;

    // escolhas que sobrevivem a troca de tela (ex.: ir aos detalhes e voltar)
    static Filtro filtro = Filtro.TODOS;
    private static int ordem = 0;
    private static String busca = "";

    private PainelLista() { }

    static Node criar(final AsteroideRepositorio repo, final Consumer<Asteroide> abrirDetalhe,
                      final Runnable aoAtualizar) {
        final boolean compacto = Estilo.W < 1200;
        final LocalDate hoje = LocalDate.now();
        final List<Asteroide> todos = new ArrayList<Asteroide>(repo.listarProximos7Dias());

        double maxLuas = 1;
        double maxVel = 1;
        for (Asteroide a : todos) {
            maxLuas = Math.max(maxLuas, a.getDistanciaKm() / Formato.DISTANCIA_LUNAR_KM);
            maxVel = Math.max(maxVel, a.getVelocidadeKmH() / 3600.0);
        }
        final double limiteLuas = Math.ceil(maxLuas);
        final double limiteVel = Math.ceil(maxVel);

        final int[] tamanho = { 0 };
        final Radar radar = new Radar(compacto ? 168 : 188);

        // ================= painel da direita =================
        final Label rotaNome = Tema.texto("—", 14, Tema.TEXTO, true);
        rotaNome.setMaxWidth(90);
        final Label rotaDist = Tema.texto("", 12, Tema.LARANJA, true);

        VBox rotaEsq = new VBox(2, Tema.texto("DE", 10, Tema.SUAVE, false),
                Tema.texto("Terra", 14, Tema.TEXTO, true));
        VBox rotaMeio = new VBox(2, Tema.texto("A", 10, Tema.SUAVE, false), rotaDist);
        rotaMeio.setAlignment(Pos.CENTER);
        VBox rotaDir = new VBox(2, Tema.texto("PARA", 10, Tema.SUAVE, false), rotaNome);
        rotaDir.setAlignment(Pos.CENTER_RIGHT);
        HBox cabRota = new HBox(6, rotaEsq, espaco(), rotaMeio, espaco(), rotaDir);
        cabRota.setAlignment(Pos.CENTER);

        StackPane radarBox = new StackPane(radar.getNode());

        HBox legenda = new HBox(10,
                Tema.texto("● Normal", 10, Tema.SUAVE, false),
                Tema.texto("● Perigoso", 10, Tema.PERIGO, false),
                Tema.texto("● Favorito", 10, Tema.LARANJA, false));
        legenda.setAlignment(Pos.CENTER);

        // ---- filtros avancados (escondidos por padrao) ----
        final ToggleGroup grupoTam = new ToggleGroup();
        final ToggleButton[] botoesTam = new ToggleButton[NOMES_TAMANHO.length];
        FlowPane tamanhos = new FlowPane(6, 6);
        for (int i = 0; i < NOMES_TAMANHO.length; i++) {
            final ToggleButton t = new ToggleButton(NOMES_TAMANHO[i]);
            t.setToggleGroup(grupoTam);
            t.setUserData(Integer.valueOf(i));
            t.setStyle(Tema.chipSelecionavel(false));
            t.selectedProperty().addListener((o, antes, sel) -> t.setStyle(Tema.chipSelecionavel(sel)));
            botoesTam[i] = t;
            tamanhos.getChildren().add(t);
        }

        final Slider sDist = new Slider(0, limiteLuas, limiteLuas);
        final Slider sVel = new Slider(0, limiteVel, 0);
        estilizarSlider(sDist);
        estilizarSlider(sVel);
        final Label vDist = Tema.texto("até " + Formato.decimal(limiteLuas, 1) + "× a Lua",
                12, Tema.LARANJA, true);
        final Label vVel = Tema.texto("a partir de " + Formato.decimal(0, 1) + " km/s",
                12, Tema.LARANJA, true);
        HBox linhaDist = new HBox(Tema.texto("Distância máx.", 11, Tema.SUAVE, false), espaco(), vDist);
        HBox linhaVel = new HBox(Tema.texto("Velocidade mín.", 11, Tema.SUAVE, false), espaco(), vVel);

        final VBox avancado = new VBox(10, Tema.texto("Tamanho", 11, Tema.SUAVE, false), tamanhos,
                linhaDist, sDist, linhaVel, sVel);
        avancado.setVisible(false);
        avancado.setManaged(false);

        final Label alternarAvancado = Tema.chip("Filtros avançados ▾");
        alternarAvancado.setOnMouseClicked(e -> {
            boolean abrir = !avancado.isVisible();
            avancado.setVisible(abrir);
            avancado.setManaged(abrir);
            alternarAvancado.setText("Filtros avançados " + (abrir ? "▴" : "▾"));
        });
        HBox boxAlternar = new HBox(alternarAvancado);
        boxAlternar.setAlignment(Pos.CENTER);

        final double larguraDireita = compacto ? 214 : 240;
        VBox painelDireito = new VBox(14, cabRota, radarBox, legenda, boxAlternar, avancado);
        painelDireito.setPadding(new Insets(18));
        painelDireito.setStyle(Tema.PAINEL);
        painelDireito.setPrefWidth(larguraDireita);
        painelDireito.setMinWidth(larguraDireita);
        painelDireito.setMaxWidth(larguraDireita);

        ScrollPane direita = new ScrollPane(painelDireito);
        direita.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        direita.setStyle("-fx-base: #2a1c15; -fx-background: transparent; -fx-background-color: transparent;");
        direita.setPrefWidth(larguraDireita + 6);
        direita.setMinWidth(larguraDireita + 6);
        direita.setMaxWidth(larguraDireita + 6);

        // ================= area da esquerda =================
        final TextField campoBusca = new TextField(busca);
        Tema.campo(campoBusca);
        campoBusca.setPromptText("Buscar por nome ou ID...");

        final ToggleGroup grupo = new ToggleGroup();
        final Filtro[] valores = Filtro.values();
        final ToggleButton[] botoes = new ToggleButton[valores.length];
        HBox segmentos = new HBox(2);
        segmentos.setAlignment(Pos.CENTER_LEFT);
        segmentos.setPadding(new Insets(3));
        segmentos.setMaxWidth(Region.USE_PREF_SIZE);
        segmentos.setStyle("-fx-background-color: rgba(255,255,255,0.06); -fx-background-radius: 22;");
        for (int i = 0; i < valores.length; i++) {
            final ToggleButton b = new ToggleButton(NOMES_FILTRO[i]);
            b.setToggleGroup(grupo);
            b.setUserData(valores[i]);
            b.setStyle(Tema.segmento(false));
            b.selectedProperty().addListener((o, antes, sel) -> b.setStyle(Tema.segmento(sel)));
            botoes[i] = b;
            segmentos.getChildren().add(b);
        }

        final Label chipOrdem = Tema.chip("⇅ " + ORDENS[ordem]);
        Tooltip.install(chipOrdem, new Tooltip("Clique para mudar a ordenação"));
        HBox linhaFiltros = new HBox(10, segmentos, espaco(), chipOrdem);
        linhaFiltros.setAlignment(Pos.CENTER_LEFT);

        final Label contagem = Tema.texto("", 13, Tema.SUAVE, false);
        final Label limpar = Tema.texto("Limpar filtros", 12, Tema.SUAVE, false);
        limpar.setStyle(limpar.getStyle() + "-fx-underline: true; -fx-cursor: hand;");
        HBox linhaContagem = new HBox(contagem, espaco(), limpar);
        linhaContagem.setAlignment(Pos.CENTER_LEFT);
        linhaContagem.setPadding(new Insets(0, 4, 0, 4));

        final VBox lista = new VBox(8);
        lista.setPadding(new Insets(2, 4, 12, 2));
        ScrollPane rolagem = new ScrollPane(lista);
        Tema.rolagemTransparente(rolagem);

        VBox esquerda = new VBox(12, campoBusca, linhaFiltros, linhaContagem, rolagem);
        VBox.setVgrow(rolagem, Priority.ALWAYS);

        // ================= logica =================
        final Asteroide[] primeiro = new Asteroide[1];
        final Consumer<Asteroide> mostrarRota = alvo -> {
            if (alvo == null) {
                rotaNome.setText("—");
                rotaDist.setText("");
                radar.destacar(null);
            } else {
                radar.destacar(alvo.getId());
                rotaNome.setText(alvo.getNome());
                rotaDist.setText(Formato.decimal(alvo.getDistanciaKm() / Formato.DISTANCIA_LUNAR_KM, 1)
                        + "× Lua");
            }
        };
        final Runnable aoSairDaLinha = () -> mostrarRota.accept(primeiro[0]);

        final Runnable[] atualizar = new Runnable[1];
        atualizar[0] = () -> {
            String q = busca.trim().toLowerCase();
            List<Asteroide> filtrados = new ArrayList<Asteroide>();
            for (Asteroide a : todos) {
                if (!passaBase(filtro, a, hoje, repo)) {
                    continue;
                }
                if (!q.isEmpty() && !a.getNome().toLowerCase().contains(q) && !a.getId().contains(q)) {
                    continue;
                }
                if (!tamanhoOk(tamanho[0], a)) {
                    continue;
                }
                if (a.getDistanciaKm() / Formato.DISTANCIA_LUNAR_KM > sDist.getValue() + 0.0001) {
                    continue;
                }
                if (a.getVelocidadeKmH() / 3600.0 < sVel.getValue() - 0.0001) {
                    continue;
                }
                filtrados.add(a);
            }
            Collections.sort(filtrados, comparador(ordem));

            lista.getChildren().clear();
            if (filtrados.isEmpty()) {
                Label vazio = Tema.texto("Nenhum asteroide encontrado.", 14, Tema.SUAVE, false);
                vazio.setPadding(new Insets(28, 0, 28, 8));
                lista.getChildren().add(vazio);
            } else {
                lista.getChildren().add(cabecalhoColunas(compacto));
                for (Asteroide a : filtrados) {
                    lista.getChildren().add(linha(a, repo, abrirDetalhe, atualizar[0], mostrarRota,
                            aoSairDaLinha, compacto));
                }
            }

            contagem.setText(filtrados.size() + (filtrados.size() == 1 ? " asteroide" : " asteroides"));
            radar.atualizar(filtrados, repo);
            primeiro[0] = filtrados.isEmpty() ? null : filtrados.get(0);
            mostrarRota.accept(primeiro[0]);
            aoAtualizar.run();
        };

        botoes[filtro.ordinal()].setSelected(true);
        botoesTam[0].setSelected(true);

        grupo.selectedToggleProperty().addListener((o, antigo, novo) -> {
            if (novo == null) {
                if (antigo != null) {
                    antigo.setSelected(true);
                }
                return;
            }
            filtro = (Filtro) novo.getUserData();
            atualizar[0].run();
        });
        grupoTam.selectedToggleProperty().addListener((o, antigo, novo) -> {
            if (novo == null) {
                if (antigo != null) {
                    antigo.setSelected(true);
                }
                return;
            }
            tamanho[0] = ((Integer) novo.getUserData()).intValue();
            atualizar[0].run();
        });
        sDist.valueProperty().addListener((o, antigo, novo) -> {
            vDist.setText("até " + Formato.decimal(sDist.getValue(), 1) + "× a Lua");
            atualizar[0].run();
        });
        sVel.valueProperty().addListener((o, antigo, novo) -> {
            vVel.setText("a partir de " + Formato.decimal(sVel.getValue(), 1) + " km/s");
            atualizar[0].run();
        });
        campoBusca.textProperty().addListener((o, antigo, novo) -> {
            busca = novo == null ? "" : novo;
            atualizar[0].run();
        });

        chipOrdem.setOnMouseClicked(e -> {
            ordem = (ordem + 1) % ORDENS.length;
            chipOrdem.setText("⇅ " + ORDENS[ordem]);
            atualizar[0].run();
        });
        limpar.setOnMouseClicked(e -> {
            busca = "";
            campoBusca.setText("");
            ordem = 0;
            chipOrdem.setText("⇅ " + ORDENS[ordem]);
            sDist.setValue(limiteLuas);
            sVel.setValue(0);
            botoesTam[0].setSelected(true);
            botoes[0].setSelected(true);
            atualizar[0].run();
        });

        atualizar[0].run();

        HBox raiz = new HBox(18, esquerda, direita);
        HBox.setHgrow(esquerda, Priority.ALWAYS);
        esquerda.setMinWidth(0);
        return raiz;
    }

    // =====================================================================
    // Linhas da lista
    // =====================================================================

    /** Titulos das colunas (rolam junto com a lista, para ficarem sempre alinhados). */
    private static Node cabecalhoColunas(boolean compacto) {
        HBox h = new HBox(8);
        h.setPadding(new Insets(0, 14, 2, 14));
        if (!compacto) {
            h.getChildren().add(fixo(W_ICONE));
        }
        Label nome = Tema.texto("Asteroide", 11, Tema.SUAVE, false);
        nome.setMinWidth(90);
        nome.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(nome, Priority.ALWAYS);
        h.getChildren().addAll(nome,
                titulo("Aproximação", W_DATA),
                titulo("Velocidade", W_VEL),
                titulo("Distância", W_DIST),
                titulo("Diâmetro", W_DIAM),
                fixo(W_ACAO));
        return h;
    }

    private static Label titulo(String t, double largura) {
        Label l = Tema.texto(t, 11, Tema.SUAVE, false);
        fixarLargura(l, largura);
        return l;
    }

    private static Node linha(final Asteroide a, final AsteroideRepositorio repo,
                              final Consumer<Asteroide> abrirDetalhe, final Runnable aoFavoritar,
                              final Consumer<Asteroide> aoPassar, final Runnable aoSair,
                              boolean compacto) {
        boolean fav = repo.isFavorito(a.getId());

        // identificacao: nome + ID (+ aviso de perigo)
        HBox sub = new HBox(6, Tema.texto("ID " + a.getId(), 11, Tema.SUAVE, false));
        if (a.isPerigoso()) {
            sub.getChildren().add(Tema.texto("● perigoso", 11, Tema.PERIGO, true));
        }
        VBox ident = new VBox(2, Tema.texto(a.getNome(), 14, Tema.TEXTO, true), sub);
        ident.setMinWidth(90);
        ident.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(ident, Priority.ALWAYS);

        // dados
        Label cData = celula(Formato.diaHora(a.getDataHora()), W_DATA);
        Label cVel = celula(Formato.velocidade(a.getVelocidadeKmH()), W_VEL);
        Label cDist = celula(Formato.distancia(a.getDistanciaKm()), W_DIST);
        Label cDiam = celula(Formato.diametro(a.getDiametroMinM(), a.getDiametroMaxM()), W_DIAM);

        // favorito + seta
        Label estrela = new Label(fav ? "★" : "☆");
        estrela.setStyle("-fx-text-fill: " + (fav ? Tema.LARANJA : Tema.SUAVE)
                + "; -fx-font-size: 18px; -fx-cursor: hand;");
        Tooltip.install(estrela, new Tooltip(fav ? "Remover dos favoritos" : "Adicionar aos favoritos"));
        estrela.setOnMouseClicked(e -> {
            repo.definirFavorito(a.getId(), !repo.isFavorito(a.getId()));
            e.consume();
            aoFavoritar.run();
        });
        HBox acao = new HBox(8, estrela, Tema.texto("›", 22, Tema.SUAVE, false));
        acao.setAlignment(Pos.CENTER_RIGHT);
        fixarLargura(acao, W_ACAO);

        final HBox linha = new HBox(8);
        linha.setAlignment(Pos.CENTER_LEFT);
        linha.setPadding(new Insets(11, 14, 11, 14));
        if (!compacto) {
            linha.getChildren().add(iconeCometa());
        }
        linha.getChildren().addAll(ident, cData, cVel, cDist, cDiam, acao);

        final String normal = "-fx-background-color: rgba(255,255,255,0.05);"
                + "-fx-background-radius: 16; -fx-border-radius: 16; -fx-border-width: 1;"
                + "-fx-border-color: rgba(255,255,255,0.10); -fx-cursor: hand;";
        final String hover = "-fx-background-color: rgba(255,109,41,0.12);"
                + "-fx-background-radius: 16; -fx-border-radius: 16; -fx-border-width: 1;"
                + "-fx-border-color: " + Tema.LARANJA + "; -fx-cursor: hand;";
        linha.setStyle(normal);
        linha.setOnMouseEntered(e -> {
            linha.setStyle(hover);
            aoPassar.accept(a);
        });
        linha.setOnMouseExited(e -> {
            linha.setStyle(normal);
            aoSair.run();
        });
        linha.setOnMouseClicked(e -> abrirDetalhe.accept(a));
        return linha;
    }

    private static Label celula(String valor, double largura) {
        Label l = Tema.texto(valor, 13, Tema.TEXTO, false);
        fixarLargura(l, largura);
        return l;
    }

    private static Node iconeCometa() {
        Circle c = new Circle(W_ICONE / 2, Color.rgb(255, 109, 41, 0.14));
        Label glifo = Tema.texto("☄", 16, Tema.LARANJA, false);
        return new StackPane(c, glifo);
    }

    // =====================================================================
    // Regras de filtro e ordenacao
    // =====================================================================

    private static boolean passaBase(Filtro f, Asteroide a, LocalDate hoje, AsteroideRepositorio repo) {
        LocalDate dia = a.getDataHora().toLocalDate();
        switch (f) {
            case HOJE:
                return dia.equals(hoje);
            case PROXIMOS:
                return dia.isAfter(hoje);
            case PERIGOSOS:
                return a.isPerigoso();
            case FAVORITOS:
                return repo.isFavorito(a.getId());
            default:
                return true;
        }
    }

    private static boolean tamanhoOk(int categoria, Asteroide a) {
        double m = a.getDiametroMedioM();
        switch (categoria) {
            case 1:
                return m < 50;
            case 2:
                return m >= 50 && m <= 140;
            case 3:
                return m > 140;
            default:
                return true;
        }
    }

    private static Comparator<Asteroide> comparador(int o) {
        switch (o) {
            case 1:
                return (x, y) -> Double.compare(x.getDistanciaKm(), y.getDistanciaKm());
            case 2:
                return (x, y) -> Double.compare(y.getVelocidadeKmH(), x.getVelocidadeKmH());
            case 3:
                return (x, y) -> Double.compare(y.getDiametroMedioM(), x.getDiametroMedioM());
            default:
                return (x, y) -> x.getDataHora().compareTo(y.getDataHora());
        }
    }

    // =====================================================================
    // Pecas
    // =====================================================================

    private static Region espaco() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    private static Region fixo(double largura) {
        Region r = new Region();
        fixarLargura(r, largura);
        return r;
    }

    private static void fixarLargura(Region n, double largura) {
        n.setMinWidth(largura);
        n.setPrefWidth(largura);
        n.setMaxWidth(largura);
    }

    /** Deixa o slider escuro com a bolinha laranja (so da para mexer depois que ele aparece). */
    private static void estilizarSlider(final Slider s) {
        s.setStyle("-fx-base: #2a1c15;");
        s.sceneProperty().addListener((o, antiga, cena) -> {
            if (cena != null) {
                Platform.runLater(() -> {
                    s.applyCss();
                    s.layout();
                    Node bolinha = s.lookup(".thumb");
                    if (bolinha != null) {
                        bolinha.setStyle("-fx-background-color: " + Tema.LARANJA
                                + "; -fx-background-insets: 0; -fx-background-radius: 20;");
                    }
                    Node trilho = s.lookup(".track");
                    if (trilho != null) {
                        trilho.setStyle("-fx-background-color: rgba(255,255,255,0.18);"
                                + "-fx-background-insets: 0; -fx-background-radius: 4;");
                    }
                });
            }
        });
    }
}
