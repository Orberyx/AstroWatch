
package io.github.orberyx.astrowatch.database;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Scanner;

public class DatabaseSetupTest {

    public static void main(String[] args) {

        System.out.println("=== TESTE DO BANCO ASTROWATCH ===");

        System.out.println("Sistema operacional: "
                + MySQLSetupGuide.identificarSistema());

        System.out.println("Verificando servidor MySQL...");

        try {

            if (DatabaseSetup.preparar()) {

                System.out.println("MySQL conectado!");
                System.out.println("Banco e tabelas preparados!");
                System.out.println("Teste concluido com sucesso!");

            } else {

                System.out.println("MySQL indisponivel.");
                System.out.println("Verifique se esta instalado "
                        + "e em funcionamento.");

                System.out.println("Deseja abrir o guia "
                        + "de instalacao? (S/N)");

                try (Scanner scanner = new Scanner(System.in)) {

                    String resposta = scanner.nextLine();

                    if (resposta.trim().equalsIgnoreCase("S")) {

                        System.out.println(
                                MySQLSetupGuide.obterLinkGuia()
                        );

                        MySQLSetupGuide.abrirGuia();

                    } else {

                        System.out.println("Teste encerrado.");
                    }
                }
            }

        } catch (SQLException e) {

            System.out.println("Erro SQL: " + e.getMessage());

        } catch (IOException e) {

            System.out.println("Erro de arquivo ou navegador: "
                    + e.getMessage());

        } catch (IllegalStateException e) {

            System.out.println("Erro de configuracao: "
                    + e.getMessage());
        }
    }
}
