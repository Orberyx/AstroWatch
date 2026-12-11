package io.github.orberyx.agenda;

import io.github.orberyx.agenda.controller.AgendaController;
import io.github.orberyx.agenda.dao.ContatoDAO;
import io.github.orberyx.agenda.database.Conexao;
import io.github.orberyx.agenda.database.DatabaseSetupDialog;
import io.github.orberyx.agenda.ui.AgendaView;
import io.github.orberyx.agenda.ui.TemaAgenda;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Ponto de entrada da Agenda de Contatos Orberyx.
 *
 * Inicializa a conexao, prepara o banco de dados,
 * instancia as camadas do MVC e abre a interface.
 */
public class App extends Application {

    private Conexao conexao;

    public static void main(String[] args) {

        launch(args);
    }

    @Override
    public void start(Stage stage) {

        Platform.setImplicitExit(false);

        conexao = new Conexao();

        if (!DatabaseSetupDialog.preparar(conexao)) {

            Platform.exit();

            return;
        }

        ContatoDAO dao = new ContatoDAO(conexao);

        AgendaController controller =
                new AgendaController(dao);

        Node agenda = AgendaView.criar(
                controller,
                stage::close
        );

        StackPane raiz = new StackPane(agenda);

        Scene cena = new Scene(
                raiz,
                TemaAgenda.W,
                TemaAgenda.H
        );

        stage.setTitle(
                "Orberyx - Agenda de Contatos"
        );

        stage.setScene(cena);

        stage.setMinWidth(1000);
        stage.setMinHeight(640);

        stage.setResizable(true);

        stage.centerOnScreen();

        stage.show();

        Platform.setImplicitExit(true);
    }

    @Override
    public void stop() {

        if (conexao != null) {

            conexao.configurarCredenciais(
                    null, null
            );
        }
    }
}
