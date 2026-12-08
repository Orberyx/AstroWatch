package io.github.orberyx.astrowatch.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Espaco da Agenda de Contatos.
 * Troque o conteudo deste metodo pela sua agenda (ou chame a sua tela daqui).
 */
final class TelaAgenda {

    private TelaAgenda() { }

    static Node criar(Runnable voltar) {
        Label aviso = new Label("Em constru\u00e7\u00e3o \u2014 coloque aqui a sua agenda.");
        aviso.setStyle("-fx-text-fill: #b8b8c8; -fx-font-size: 15px;");

        VBox caixa = new VBox(14);
        caixa.setAlignment(Pos.CENTER);
        caixa.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
        caixa.getChildren().addAll(Estilo.marca(),
                Estilo.titulo("Agenda de Contatos", 38), aviso);

        Button bVoltar = Estilo.botaoVoltar();
        bVoltar.setOnAction(ev -> voltar.run());
        StackPane.setAlignment(bVoltar, Pos.TOP_LEFT);
        StackPane.setMargin(bVoltar, new Insets(22, 0, 0, 26));

        StackPane raiz = new StackPane(caixa, bVoltar);
        return raiz;
    }
}
