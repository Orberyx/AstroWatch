package io.github.orberyx.astrowatch.nasa;

import io.github.orberyx.astrowatch.dao.AsteroideDAO;
import io.github.orberyx.astrowatch.dao.AproximacaoDAO;
import io.github.orberyx.astrowatch.model.Asteroide;
import io.github.orberyx.astrowatch.model.Aproximacao;
import io.github.orberyx.astrowatch.nasa.mapper.AsteroideMapper;
import io.github.orberyx.astrowatch.nasa.mapper.AproximacaoMapper;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class SincronizacaoNasaService {

    private final NasaApiService nasaApiService;

    private final AsteroideDAO asteroideDAO =
            new AsteroideDAO();

    private final AproximacaoDAO aproximacaoDAO =
            new AproximacaoDAO();

    public SincronizacaoNasaService(String apiKey) {

        if (apiKey == null || apiKey.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Chave da API NASA nao informada."
            );
        }

        AproximacaoMapper aproximacaoMapper =
                new AproximacaoMapper();

        AsteroideMapper asteroideMapper =
                new AsteroideMapper(aproximacaoMapper);

        nasaApiService = new NasaApiService(
                apiKey.trim(),
                asteroideMapper
        );
    }

    public int sincronizarProximos7Dias()
            throws SQLException {

        LocalDate inicio = LocalDate.now();
        LocalDate fim = inicio.plusDays(6);

        List<Asteroide> asteroides =
                nasaApiService.buscarAsteroides(
                        inicio, fim
                );

        int quantidade = 0;

        for (Asteroide asteroide : asteroides) {

            asteroideDAO.salvar(asteroide);

            for (Aproximacao aproximacao :
                    asteroide.getAproximacoes()) {

                aproximacaoDAO.salvar(aproximacao);
            }

            quantidade++;
        }

        return quantidade;
    }
}
