
package io.github.orberyx.astrowatch.database;

import java.io.IOException;
import java.net.Socket;
import java.net.InetSocketAddress;
import java.sql.SQLException;

public class DatabaseSetup {

    public static boolean servidorAcessivel() {

        try (Socket socket = new Socket()) {

            socket.connect(
                    new InetSocketAddress("localhost", 3306),
                    2000
            );

            return true;

        } catch (IOException e) {

            return false;
        }
    }

    public static boolean preparar()
            throws SQLException, IOException {

        if (!servidorAcessivel()) {
            return false;
        }

        DatabaseInitializer.inicializar();

        return true;
    }
}
