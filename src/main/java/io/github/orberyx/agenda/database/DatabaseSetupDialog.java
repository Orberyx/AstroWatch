package io.github.orberyx.agenda.database;

import io.github.orberyx.agenda.ui.TemaAgenda;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.awt.Desktop;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Optional;

/**
 * Adaptado da infraestrutura de configuracao
 * do MySQL desenvolvida para o AstroWatch.
 */
public final class DatabaseSetupDialog {

    private DatabaseSetupDialog() {
    }

    public static boolean preparar(Conexao conexao) {

        while (true) {

            if (!servidorAcessivel()) {

                if (!solicitarMySQL()) {
                    return false;
                }

                continue;
            }

            if (!conexao.possuiCredenciais()) {

                if (!solicitarCredenciais(conexao)) {
                    return false;
                }
            }

            try {

                InicializadorBanco inicializador =
                        new InicializadorBanco(conexao);

                boolean bancoExiste =
                        inicializador.bancoExiste();

                boolean tabelaExiste =
                        bancoExiste
                        && inicializador.tabelaExiste();

                if (!bancoExiste || !tabelaExiste) {

                    if (!confirmarCriacao()) {
                        return false;
                    }
                }

                return inicializador.inicializar(true);

            } catch (SQLException e) {

                if (e.getErrorCode() == 1045) {

                    mostrarErro(
                            "Usuario ou senha do MySQL invalidos."
                    );

                    conexao.configurarCredenciais(
                            null, null
                    );

                } else {

                    mostrarErro(
                            "Nao foi possivel preparar o banco."
                            + "\nCodigo: " + e.getErrorCode()
                            + "\nSQLState: " + e.getSQLState()
                            + "\n" + e.getMessage()
                    );

                    return false;
                }

            } catch (IllegalStateException e) {

                mostrarErro(e.getMessage());

                return false;
            }
        }
    }

    private static boolean servidorAcessivel() {

        try (Socket socket = new Socket()) {

            socket.connect(
                    new InetSocketAddress(
                            "localhost", 3306
                    ),
                    2000
            );

            return true;

        } catch (IOException e) {

            return false;
        }
    }

    private static boolean solicitarMySQL() {

        Alert alerta = new Alert(
                Alert.AlertType.WARNING
        );

        alerta.setTitle("Orberyx - Agenda");

        alerta.setHeaderText(
                "MySQL indisponivel"
        );

        alerta.setContentText(
                "Instale ou inicie o MySQL Server."
                + "\nServidor esperado: localhost:3306"
                + "\nSistema: " + identificarSistema()
        );

        ButtonType guia = new ButtonType(
                "Abrir guia"
        );

        ButtonType tentar = new ButtonType(
                "Tentar novamente"
        );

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

            abrirGuia();
        }

        return true;
    }

    private static boolean solicitarCredenciais(
            Conexao conexao
    ) {

        Dialog<ButtonType> dialogo = new Dialog<>();

        dialogo.setTitle("Orberyx - Agenda");

        dialogo.setHeaderText(
                "Configuracao do MySQL"
        );

        ButtonType conectar = new ButtonType(
                "Conectar",
                ButtonBar.ButtonData.OK_DONE
        );

        DialogPane painel =
                dialogo.getDialogPane();

        painel.getButtonTypes().addAll(
                conectar,
                ButtonType.CANCEL
        );

        painel.setStyle(
                "-fx-background-color: #211b26;"
                + "-fx-base: #302437;"
        );

        TextField usuario = new TextField("root");

        PasswordField senha = new PasswordField();

        senha.setPromptText("Senha do MySQL");

        TemaAgenda.campo(usuario);
        TemaAgenda.campo(senha);

        GridPane grid = new GridPane();

        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        grid.add(
                TemaAgenda.rotulo("Servidor:"), 0, 0
        );

        grid.add(
                TemaAgenda.rotulo("localhost:3306"), 1, 0
        );

        grid.add(
                TemaAgenda.rotulo("Usuario:"), 0, 1
        );

        grid.add(usuario, 1, 1);

        grid.add(
                TemaAgenda.rotulo("Senha:"), 0, 2
        );

        grid.add(senha, 1, 2);

        painel.setContent(grid);

        painel.lookupButton(conectar)
                .disableProperty()
                .bind(usuario.textProperty().isEmpty());

        Optional<ButtonType> resposta =
                dialogo.showAndWait();

        if (resposta.isPresent()
                && resposta.get() == conectar) {

            conexao.configurarCredenciais(
                    usuario.getText().trim(),
                    senha.getText()
            );

            senha.clear();

            return true;
        }

        senha.clear();

        return false;
    }

    private static boolean confirmarCriacao() {

        Alert alerta = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        alerta.setTitle("Banco da agenda");

        alerta.setHeaderText(
                "Preparar banco de dados"
        );

        alerta.setContentText(
                "A agenda precisa do banco dbAgenda "
                + "e da tabela tbContato."
                + "\nAutoriza a criacao dos elementos ausentes?"
                + "\nOs contatos existentes serao preservados."
        );

        Optional<ButtonType> resposta =
                alerta.showAndWait();

        return resposta.isPresent()
                && resposta.get() == ButtonType.OK;
    }

    private static String identificarSistema() {

        String sistema = System.getProperty("os.name")
                .toLowerCase(Locale.ROOT);

        if (sistema.contains("mac")) {
            return "macOS";
        }

        if (sistema.contains("win")) {
            return "Windows";
        }

        if (sistema.contains("linux")) {
            return "Linux";
        }

        return "Desconhecido";
    }

    private static String obterLinkGuia() {

        String base =
                "https://dev.mysql.com/doc/refman/8.4/en/";

        switch (identificarSistema()) {

            case "Windows":
                return base + "windows-installation.html";

            case "macOS":
                return base + "macos-installation.html";

            case "Linux":
                return base + "linux-installation.html";

            default:
                return base + "installing.html";
        }
    }

    private static void abrirGuia() {

        String link = obterLinkGuia();

        try {

            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(
                            Desktop.Action.BROWSE
                    )) {

                Desktop.getDesktop().browse(
                        URI.create(link)
                );

            } else {

                mostrarErro(
                        "Acesse o guia:\n" + link
                );
            }

        } catch (
                IOException |
                UnsupportedOperationException |
                SecurityException e
        ) {

            mostrarErro(
                    "Nao foi possivel abrir o navegador."
                    + "\nAcesse:\n" + link
            );
        }
    }

    private static void mostrarErro(String mensagem) {

        Alert alerta = new Alert(
                Alert.AlertType.ERROR
        );

        alerta.setTitle("Orberyx - Agenda");

        alerta.setHeaderText(
                "Erro no banco de dados"
        );

        alerta.setContentText(mensagem);

        alerta.showAndWait();
    }
}
