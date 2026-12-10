package io.github.orberyx.astrowatch.nasa;

import io.github.orberyx.astrowatch.dao.AsteroideDAO;
import io.github.orberyx.astrowatch.database.DatabaseConnection;
import io.github.orberyx.astrowatch.database.DatabaseSetup;
import io.github.orberyx.astrowatch.model.Asteroide;
import io.github.orberyx.astrowatch.model.Aproximacao;

import java.time.LocalDate;
import java.util.List;

public class NasaIntegracaoManual {

    public static void main(String[] args)
            throws Exception {

        System.out.println(
                "INICIANDO TESTE DE INTEGRACAO"
        );

        verificar(
                DatabaseConnection.possuiCredenciais(),
                "Credenciais configuradas"
        );

        verificar(
                DatabaseSetup.preparar(),
                "MySQL acessivel e inicializado"
        );

        SincronizacaoNasaService servico =
                new SincronizacaoNasaService(
                        NasaApiConfig.obterChave()
                );

        int quantidade =
                servico.sincronizarProximos7Dias();

        verificar(
                quantidade > 0,
                "NASA retornou asteroides"
        );

        System.out.println(
                "Registros processados: " + quantidade
        );

        AsteroideDAO dao = new AsteroideDAO();

        List<Asteroide> asteroides =
                dao.listarProximos7Dias();

        verificar(
                !asteroides.isEmpty(),
                "Asteroides recuperados do MySQL"
        );

        LocalDate hoje = LocalDate.now();

        int aproximacoes = 0;

        for (Asteroide asteroide : asteroides) {

            verificar(
                    asteroide.getIdNasa() != null
                    && asteroide.getIdNasa().matches("[0-9]+"),
                    "Identificador numerico NASA"
            );

            verificar(
                    asteroide.getNome() != null
                    && !asteroide.getNome().trim().isEmpty(),
                    "Nome do asteroide"
            );

            for (Aproximacao p :
                    asteroide.getAproximacoes()) {

                verificar(
                        !p.getDataAproximacao()
                                .isBefore(hoje)
                        && !p.getDataAproximacao()
                                .isAfter(hoje.plusDays(6)),
                        "Data dentro do intervalo"
                );

                aproximacoes++;
            }
        }

        verificar(
                aproximacoes > 0,
                "Aproximacoes recuperadas"
        );

        System.out.println(
                "Asteroides no MySQL: "
                + asteroides.size()
        );

        System.out.println(
                "Aproximacoes: " + aproximacoes
        );

        System.out.println(
                "TODOS OS TESTES DE INTEGRACAO APROVADOS!"
        );
    }

    private static void verificar(
            boolean condicao,
            String teste
    ) {

        if (!condicao) {

            throw new AssertionError(
                    "FALHOU: " + teste
            );
        }

        System.out.println("OK: " + teste);
    }
}
