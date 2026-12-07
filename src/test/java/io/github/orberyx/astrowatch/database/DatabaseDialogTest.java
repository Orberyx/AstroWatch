
package io.github.orberyx.astrowatch.database;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

public class DatabaseDialogTest extends Application {

    @Override
    public void start(Stage stage) {

        Platform.setImplicitExit(false);

        try {
            boolean resultado = DatabaseSetupDialog.preparar();

            if (resultado) {
                System.out.println("Banco preparado com sucesso!");
            } else {
                System.out.println("Configuracao cancelada.");
            }
        } finally {
            Platform.exit();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
