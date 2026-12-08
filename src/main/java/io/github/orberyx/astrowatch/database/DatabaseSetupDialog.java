
package io.github.orberyx.astrowatch.database;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class DatabaseSetupDialog {

    public static boolean preparar() {

        while (true) {

            if (!DatabaseSetup.servidorAcessivel()) {

                Alert alerta = new Alert(
                        Alert.AlertType.WARNING
                );

                alerta.setTitle("AstroWatch");
                alerta.setHeaderText("MySQL indisponivel");

                alerta.setContentText(
                        "Instale ou inicie o MySQL Server.\n"
                                + "Sistema: "
                                + MySQLSetupGuide.identificarSistema()
                );

                ButtonType guia = new ButtonType("Abrir guia");
                ButtonType tentar = new ButtonType("Tentar novamente");

                alerta.getButtonTypes().setAll(
                        guia,
                        tentar,
                        ButtonType.CANCEL
                );

                Optional<ButtonType> resposta =
                        alerta.showAndWait();

                if (!resposta.isPresent()
                        || resposta.get() == ButtonType.CANCEL) {

                    return false;
                }

                if (resposta.get() == guia) {

                    try {
                        MySQLSetupGuide.abrirGuia();
                    } catch (IOException e) {
                        mostrarErro(e.getMessage());
                    }
                }

                continue;
            }

            if (!DatabaseConnection.possuiCredenciais()) {

                if (!solicitarCredenciais()) {
                    return false;
                }
            }

            try {

                if (DatabaseSetup.preparar()) {
                    return true;
                }

            } catch (SQLException e) {

                mostrarErro(e.getMessage());

                if (e.getErrorCode() == 1045) {

                    DatabaseConnection.configurarCredenciais(
                            null, null
                    );

                } else {
                    return false;
                }

            } catch (IOException | IllegalStateException e) {

                mostrarErro(e.getMessage());

                return false;
            }
        }
    }

    private static boolean solicitarCredenciais() {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("AstroWatch");
        dialog.setHeaderText("Configuracao do MySQL");

        ButtonType conectar = new ButtonType(
                "Conectar",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                conectar,
                ButtonType.CANCEL
        );

        TextField usuario = new TextField("root");

        PasswordField senha = new PasswordField();

        senha.setPromptText("Senha do MySQL");

        GridPane grid = new GridPane();

        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Servidor:"), 0, 0);
        grid.add(new Label("localhost:3306"), 1, 0);

        grid.add(new Label("Usuario:"), 0, 1);
        grid.add(usuario, 1, 1);

        grid.add(new Label("Senha:"), 0, 2);
        grid.add(senha, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().lookupButton(conectar)
                .disableProperty()
                .bind(usuario.textProperty().isEmpty());

        Optional<ButtonType> resposta =
                dialog.showAndWait();

        if (resposta.isPresent()
                && resposta.get() == conectar) {

            DatabaseConnection.configurarCredenciais(
                    usuario.getText().trim(),
                    senha.getText()
            );

            senha.clear();

            return true;
        }

        return false;
    }

    private static void mostrarErro(String mensagem) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("AstroWatch");
        alerta.setHeaderText("Erro no banco de dados");
        alerta.setContentText(mensagem);

        alerta.showAndWait();
    }
}
