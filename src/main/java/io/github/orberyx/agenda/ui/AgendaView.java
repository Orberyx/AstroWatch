package io.github.orberyx.agenda.ui;

import io.github.orberyx.agenda.controller.AgendaController;
import io.github.orberyx.agenda.model.Contato;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Collections;
import java.util.Locale;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.function.Function;

/**
 * Interface grafica da Agenda de Contatos.
 *
 * Preserva a arquitetura MVC do projeto
 * didatico de Roger Sarmento e utiliza
 * a identidade visual de Nivea.
 */
public final class AgendaView {

    private final AgendaController controller;

    private final TableView<Contato> tabela =
            new TableView<>();

    private final Label status =
            TemaAgenda.rotulo("");
    private final TextField pesquisa = new TextField();

private final ComboBox<String> filtroCategoria =
        new ComboBox<>();

private final CheckBox somenteFavoritos =
        new CheckBox("Somente favoritos");

private List<Contato> contatosCarregados =
        Collections.emptyList();
    
    public AgendaView(AgendaController controller) {

        this.controller = controller;
    }

    public static Node criar(
            AgendaController controller,
            Runnable voltar
    ) {

        return new AgendaView(controller)
                .construir(voltar);
    }

    private Node construir(Runnable voltar) {

        Button bVoltar = TemaAgenda.botaoVoltar();

        bVoltar.setOnAction(e -> voltar.run());

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        HBox cabecalho = new HBox(
                12,
                TemaAgenda.marca(),
                espaco,
                bVoltar
        );

        cabecalho.setAlignment(Pos.CENTER_LEFT);

        Label titulo = TemaAgenda.titulo(
                "Agenda de Contatos"
        );

        Label subtitulo = TemaAgenda.rotulo(
                "Gerencie suas conexoes em um so lugar."
        );

        Button novo = TemaAgenda.botaoPrimario(
                "+ Novo contato", 155, 40
        );

        Button editar =
                TemaAgenda.botaoSecundario("Editar");

        Button excluir =
                TemaAgenda.botaoExcluir();

        Button atualizar =
                TemaAgenda.botaoSecundario("Atualizar");

        novo.setOnAction(e -> abrirFormulario(null));

        editar.setOnAction(e -> {

            Contato contato = selecionado();

            if (contato != null) {
                abrirFormulario(contato);
            }
        });

        excluir.setOnAction(e -> excluirSelecionado());

        atualizar.setOnAction(e -> carregarContatos());

        editar.disableProperty().bind(
                tabela.getSelectionModel()
                        .selectedItemProperty()
                        .isNull()
        );

        excluir.disableProperty().bind(
                tabela.getSelectionModel()
                        .selectedItemProperty()
                        .isNull()
        );

        HBox acoes = new HBox(
                10, novo, editar, excluir, atualizar
        );

        acoes.setAlignment(Pos.CENTER_LEFT);

        configurarTabela();

        VBox painel = new VBox(
        14,
        criarFiltros(),
        acoes,
        tabela,
        status
);

        painel.setPadding(new Insets(20));
        painel.setStyle(TemaAgenda.PAINEL);

        VBox.setVgrow(tabela, Priority.ALWAYS);

        VBox conteudo = new VBox(
                12,
                cabecalho,
                titulo,
                subtitulo,
                painel
        );

        conteudo.setPadding(new Insets(26));

        VBox.setVgrow(painel, Priority.ALWAYS);

        StackPane raiz = new StackPane(
                TemaAgenda.fundo(),
                conteudo
        );

        raiz.setPrefSize(
                TemaAgenda.W,
                TemaAgenda.H
        );

        carregarContatos();

        return raiz;
    }

    private void configurarTabela() {

        tabela.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        tabela.setStyle(
                "-fx-base: #241b29;"
                + "-fx-control-inner-background: #211b26;"
                + "-fx-background-color: transparent;"
                + "-fx-text-background-color: #F4F0ED;"
                + "-fx-selection-bar: #63396b;"
                + "-fx-selection-bar-non-focused: #45304d;"
                + "-fx-background-radius: 12;"
                + "-fx-border-radius: 12;"
                + "-fx-border-color: #45304d;"
                + "-fx-font-size: 13px;"
        );

        tabela.setPlaceholder(
                TemaAgenda.rotulo(
                        "Nenhum contato cadastrado."
                )
        );

        tabela.getColumns().add(
                coluna(
                        "ID",
                        c -> String.valueOf(c.getId()),
                        45
                )
        );

        tabela.getColumns().add(
                coluna("Nome", Contato::getNome, 180)
        );

        tabela.getColumns().add(
                coluna("Celular", Contato::getCelular, 135)
        );

        tabela.getColumns().add(
                coluna("E-mail", Contato::getEmail, 180)
        );

        tabela.getColumns().add(
                coluna("Categoria", Contato::getCategoria, 110)
        );

        tabela.getColumns().add(
                coluna(
                        "Favorito",
                        c -> c.isFavorito()
                                ? "\u2605"
                                : "\u2606",
                        75
                )
        );

        tabela.setRowFactory(tv -> {

            TableRow<Contato> linha = new TableRow<>();

            linha.setOnMouseClicked(e -> {

                if (e.getClickCount() == 2
                        && !linha.isEmpty()) {

                    abrirFormulario(linha.getItem());
                }
            });

            return linha;
        });
    }

    private TableColumn<Contato, String> coluna(
            String titulo,
            Function<Contato, String> extrator,
            double largura
    ) {

        TableColumn<Contato, String> coluna =
                new TableColumn<>(titulo);

        coluna.setPrefWidth(largura);

        coluna.setCellValueFactory(dados ->
                new ReadOnlyStringWrapper(
                        textoSeguro(
                                extrator.apply(dados.getValue())
                        )
                )
        );

        return coluna;
    }

    private String textoSeguro(String valor) {

        return valor == null ? "" : valor;
    }

    private Contato selecionado() {

        return tabela.getSelectionModel()
                .getSelectedItem();
    }

    private void carregarContatos() {

    try {

        contatosCarregados =
                controller.listarContatos();

        String categoriaAnterior =
                filtroCategoria.getValue();

        TreeSet<String> categorias =
                new TreeSet<>();

        for (Contato contato : contatosCarregados) {

            String categoria =
                    contato.getCategoria();

            if (categoria != null
                    && !categoria.trim().isEmpty()) {

                categorias.add(categoria);
            }
        }

        filtroCategoria.setItems(
                FXCollections.observableArrayList(categorias)
        );

        if (categoriaAnterior != null
                && categorias.contains(categoriaAnterior)) {

            filtroCategoria.setValue(categoriaAnterior);

        } else {

            filtroCategoria.setValue(null);
        }

        aplicarFiltros();

    } catch (SQLException | IllegalStateException e) {

        contatosCarregados = Collections.emptyList();

        tabela.getItems().clear();

        status.setText(
                "Nao foi possivel carregar os contatos."
        );

        mostrarErro(
                "Falha ao consultar o banco de dados."
        );
    }
}
    private HBox criarFiltros() {

    pesquisa.setPromptText(
            "Pesquisar por nome ou ID..."
    );

    TemaAgenda.campo(pesquisa);

    HBox.setHgrow(pesquisa, Priority.ALWAYS);

    filtroCategoria.setPromptText(
            "Todas as categorias"
    );

    filtroCategoria.setPrefWidth(175);
    filtroCategoria.setPrefHeight(42);

    filtroCategoria.setStyle(
            "-fx-base: #302437;"
            + "-fx-background-radius: 12;"
            + "-fx-border-radius: 12;"
            + "-fx-border-color: #b03fb0;"
            + "-fx-text-base-color: #F4F0ED;"
    );

    somenteFavoritos.setStyle(
            "-fx-text-fill: " + TemaAgenda.TEXTO + ";"
    );

    Button limpar =
            TemaAgenda.botaoSecundario("Limpar");

    Button alternarFavorito =
            TemaAgenda.botaoSecundario(
                    "\u2605 Favoritar"
            );

    alternarFavorito.setStyle(
            alternarFavorito.getStyle()
            + "-fx-text-fill: "
            + TemaAgenda.DOURADO + ";"
    );

    alternarFavorito.disableProperty().bind(
            tabela.getSelectionModel()
                    .selectedItemProperty()
                    .isNull()
    );

    pesquisa.textProperty().addListener(
            (obs, antes, agora) -> aplicarFiltros()
    );

    filtroCategoria.valueProperty().addListener(
            (obs, antes, agora) -> aplicarFiltros()
    );

    somenteFavoritos.selectedProperty().addListener(
            (obs, antes, agora) -> aplicarFiltros()
    );

    limpar.setOnAction(e -> {

        pesquisa.clear();
        filtroCategoria.setValue(null);
        somenteFavoritos.setSelected(false);

        aplicarFiltros();
    });

    alternarFavorito.setOnAction(
            e -> alternarFavoritoSelecionado()
    );

    HBox filtros = new HBox(
            10,
            pesquisa,
            filtroCategoria,
            somenteFavoritos,
            alternarFavorito,
            limpar
    );

    filtros.setAlignment(Pos.CENTER_LEFT);

    return filtros;
}

private void aplicarFiltros() {

    String termo = pesquisa.getText()
            .trim()
            .toLowerCase(Locale.ROOT);

    String categoria = filtroCategoria.getValue();

    boolean favoritos = somenteFavoritos.isSelected();

    List<Contato> filtrados =
            contatosCarregados.stream()

            .filter(contato -> {

                String nome = textoSeguro(
                        contato.getNome()
                ).toLowerCase(Locale.ROOT);

                String id = String.valueOf(
                        contato.getId()
                );

                return termo.isEmpty()
                        || nome.contains(termo)
                        || id.equals(termo);
            })

            .filter(contato ->
                    categoria == null
                    || categoria.equals(
                            contato.getCategoria()
                    )
            )

            .filter(contato ->
                    !favoritos
                    || contato.isFavorito()
            )

            .collect(Collectors.toList());

    tabela.setItems(
            FXCollections.observableArrayList(filtrados)
    );

    status.setText(
            filtrados.size()
            + " de "
            + contatosCarregados.size()
            + " contato(s)."
    );
}

private void alternarFavoritoSelecionado() {

    Contato contato = selecionado();

    if (contato == null) {
        return;
    }

    try {

        boolean sucesso =
                controller.definirFavorito(
                        contato.getId(),
                        !contato.isFavorito()
                );

        if (!sucesso) {

            mostrarErro(
                    "Nao foi possivel alterar o favorito."
            );
        }

        carregarContatos();

    } catch (SQLException | IllegalStateException e) {

        mostrarErro(
                "Falha ao atualizar o favorito."
        );
    }
}
    private void abrirFormulario(Contato existente) {

        boolean edicao = existente != null;

        Dialog<ButtonType> dialogo = new Dialog<>();

        dialogo.setTitle(
                edicao ? "Editar contato" : "Novo contato"
        );

        dialogo.setHeaderText(null);
        dialogo.setResizable(true);

        if (tabela.getScene() != null) {

            dialogo.initOwner(
                    tabela.getScene().getWindow()
            );
        }

        DialogPane painel = dialogo.getDialogPane();

        painel.setStyle(
                "-fx-background-color: #211b26;"
                + "-fx-base: #302437;"
        );

        ButtonType salvar = new ButtonType(
                "Salvar",
                ButtonBar.ButtonData.OK_DONE
        );

        painel.getButtonTypes().addAll(
                salvar,
                ButtonType.CANCEL
        );

        TextField nome = new TextField();
        TextField celular = new TextField();
        TextField email = new TextField();
        TextField categoria = new TextField("Outros");

        TextArea observacoes = new TextArea();

        CheckBox favorito =
                new CheckBox("Marcar como favorito");

        favorito.setStyle(
                "-fx-text-fill: " + TemaAgenda.TEXTO + ";"
        );

        TemaAgenda.campo(nome);
        TemaAgenda.campo(celular);
        TemaAgenda.campo(email);
        TemaAgenda.campo(categoria);
        TemaAgenda.areaTexto(observacoes);

        nome.setPromptText("Nome completo");
        celular.setPromptText("(85) 99999-9999");
        email.setPromptText("contato@email.com");

        categoria.setPromptText(
                "Amigos, Familia, Estudos..."
        );

        observacoes.setPromptText(
                "Informacoes adicionais"
        );

        observacoes.setPrefRowCount(3);

        if (edicao) {

            nome.setText(
                    textoSeguro(existente.getNome())
            );

            celular.setText(
                    textoSeguro(existente.getCelular())
            );

            email.setText(
                    textoSeguro(existente.getEmail())
            );

            categoria.setText(
                    textoSeguro(existente.getCategoria())
            );

            observacoes.setText(
                    textoSeguro(existente.getObservacoes())
            );

            favorito.setSelected(
                    existente.isFavorito()
            );
        }

        VBox formulario = new VBox(
                8,
                TemaAgenda.titulo(
                        edicao ? "Editar contato" : "Novo contato"
                ),
                TemaAgenda.rotulo("Nome *"),
                nome,
                TemaAgenda.rotulo("Celular"),
                celular,
                TemaAgenda.rotulo("E-mail"),
                email,
                TemaAgenda.rotulo("Categoria"),
                categoria,
                TemaAgenda.rotulo("Observacoes"),
                observacoes,
                favorito
        );

        formulario.setPadding(new Insets(12));
        formulario.setPrefWidth(380);

        ScrollPane rolagem =
                new ScrollPane(formulario);

        TemaAgenda.rolagem(rolagem);

        rolagem.setPrefViewportHeight(485);

        painel.setContent(rolagem);

        Node botaoSalvar = painel.lookupButton(salvar);

        botaoSalvar.addEventFilter(
                ActionEvent.ACTION,
                evento -> {

                    Contato contato = new Contato(
                            edicao ? existente.getId() : 0,
                            nome.getText(),
                            celular.getText(),
                            email.getText(),
                            categoria.getText(),
                            observacoes.getText(),
                            favorito.isSelected()
                    );

                    try {

                        boolean sucesso = edicao
                                ? controller.atualizarContato(contato)
                                : controller.adicionarContato(contato);

                        if (!sucesso) {

                            evento.consume();

                            mostrarErro(
                                    "Nao foi possivel salvar o contato."
                            );
                        }

                    } catch (IllegalArgumentException e) {

                        evento.consume();
                        mostrarErro(e.getMessage());

                    } catch (
                            SQLException |
                            IllegalStateException e
                    ) {

                        evento.consume();

                        mostrarErro(
                                "Falha ao gravar no banco de dados."
                        );
                    }
                }
        );

        dialogo.showAndWait().ifPresent(resultado -> {

            if (resultado == salvar) {

                carregarContatos();
            }
        });
    }

    private void excluirSelecionado() {

        Contato contato = selecionado();

        if (contato == null) {
            return;
        }

        Alert confirmacao = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmacao.setTitle("Excluir contato");

        confirmacao.setHeaderText(
                "Deseja excluir este contato?"
        );

        confirmacao.setContentText(
                contato.getNome()
        );

        confirmacao.showAndWait().ifPresent(resultado -> {

            if (resultado != ButtonType.OK) {
                return;
            }

            try {

                boolean excluido =
                        controller.excluirContato(
                                contato.getId()
                        );

                if (!excluido) {

                    mostrarErro(
                            "Contato nao encontrado."
                    );
                }

                carregarContatos();

            } catch (SQLException | IllegalStateException e) {

                mostrarErro(
                        "Nao foi possivel excluir o contato."
                );
            }
        });
    }

    private void mostrarErro(String mensagem) {

        Alert alerta = new Alert(
                Alert.AlertType.ERROR
        );

        alerta.setTitle("Agenda de Contatos");
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);

        alerta.showAndWait();
    }
}
