package io.github.orberyx.astrowatch.nasa;

/**
 * Centraliza a configuracao da API da NASA.
 * Permite utilizar uma chave propria sem publica-la
 * no repositorio.
 */
public final class NasaApiConfig {

    private static final String VARIAVEL_AMBIENTE =
            "NASA_API_KEY";

    private static final String CHAVE_DEMONSTRACAO =
            "DEMO_KEY";

    private NasaApiConfig() {
    }

    public static String obterChave() {

        String chave = System.getenv(
                VARIAVEL_AMBIENTE
        );

        if (chave == null || chave.trim().isEmpty()) {

            return CHAVE_DEMONSTRACAO;
        }

        return chave.trim();
    }

    public static boolean utilizaChaveDemonstracao() {

        return CHAVE_DEMONSTRACAO.equals(
                obterChave()
        );
    }
}
