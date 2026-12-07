
package io.github.orberyx.astrowatch.database;

import java.awt.Desktop;
import java.net.URI;
import java.io.IOException;
import java.util.Locale;

public class MySQLSetupGuide {

    private static final String BASE_URL =
            "https://dev.mysql.com/doc/refman/8.4/en/";

    public static String identificarSistema() {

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

    public static String obterLinkGuia() {

        switch (identificarSistema()) {

            case "Windows":
                return BASE_URL + "windows-installation.html";

            case "macOS":
                return BASE_URL + "macos-installation.html";

            case "Linux":
                return BASE_URL + "linux-installation.html";

            default:
                return BASE_URL + "installing.html";
        }
    }

    public static void abrirGuia() throws IOException {

        if (Desktop.isDesktopSupported()
                && Desktop.getDesktop().isSupported(
                Desktop.Action.BROWSE)) {

            Desktop.getDesktop().browse(
                    URI.create(obterLinkGuia())
            );

        } else {

            throw new IOException(
                    "Não foi possível abrir o navegador. "
                            + "Acesse: " + obterLinkGuia()
            );
        }
    }
}
