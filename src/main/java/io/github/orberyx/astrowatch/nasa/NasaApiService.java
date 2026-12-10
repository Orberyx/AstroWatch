package io.github.orberyx.astrowatch.nasa;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import io.github.orberyx.astrowatch.model.Asteroide;
import io.github.orberyx.astrowatch.nasa.dto.AsteroideDto;
import io.github.orberyx.astrowatch.nasa.dto.FeedResponseDto;
import io.github.orberyx.astrowatch.nasa.mapper.AsteroideMapper;

public class NasaApiService {

    private static final String BASE_URL =
            "https://api.nasa.gov/neo/rest/v1/feed";

    private static final int CONNECTION_TIMEOUT = 10000;
    private static final int READ_TIMEOUT = 15000;

    private final String apiKey;
    private final AsteroideMapper mapper;

    public NasaApiService(
            String apiKey,
            AsteroideMapper mapper
    ) {
        this.apiKey = apiKey;
        this.mapper = mapper;
    }

    private String buildUrl(
            LocalDate inicio,
            LocalDate fim
    ) throws IOException {

        return BASE_URL
                + "?start_date=" + inicio
                + "&end_date=" + fim
                + "&detailed=false"
                + "&api_key="
                + URLEncoder.encode(apiKey, "UTF-8");
    }

    public List<Asteroide> buscarAsteroides(
            LocalDate inicio,
            LocalDate fim
    ) {

        if (inicio == null || fim == null
                || fim.isBefore(inicio)
                || fim.isAfter(inicio.plusDays(6))) {

            throw new IllegalArgumentException(
                    "Informe um intervalo valido de ate 7 dias."
            );
        }

        FeedResponseDto feed;

        try {

            feed = chamarApi(buildUrl(inicio, fim));

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Nao foi possivel preparar a consulta NASA."
            );
        }

        if (feed == null
                || feed.getAsteroidesPorData() == null) {

            throw new IllegalStateException(
                    "Resposta invalida da API NASA."
            );
        }

        List<Asteroide> asteroides = new ArrayList<>();

        for (List<AsteroideDto> dtoList :
                feed.getAsteroidesPorData().values()) {

            for (AsteroideDto dto : dtoList) {

                asteroides.add(
                        mapper.toAsteroide(dto)
                );
            }
        }

        return asteroides;
    }

    private FeedResponseDto chamarApi(String url) {

        HttpURLConnection connection = null;

        try {

            URL requestUrl = new URL(url);

            connection =
                    (HttpURLConnection)
                    requestUrl.openConnection();

            connection.setRequestMethod("GET");

            connection.setConnectTimeout(
                    CONNECTION_TIMEOUT
            );

            connection.setReadTimeout(
                    READ_TIMEOUT
            );

            connection.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            int status = connection.getResponseCode();

            if (status == 401 || status == 403) {

                throw new IllegalStateException(
                        "Acesso a API NASA recusado. "
                        + "Verifique a chave."
                );
            }

            if (status == 429) {

                throw new IllegalStateException(
                        "Limite de requisicoes da NASA atingido."
                );
            }

            if (status != 200) {

                throw new IllegalStateException(
                        "Erro HTTP " + status
                        + " na API NASA."
                );
            }

            try (BufferedReader reader =
                         new BufferedReader(
                                 new InputStreamReader(
                                         connection.getInputStream(),
                                         StandardCharsets.UTF_8
                                 )
                         )) {

                Gson gson = new Gson();

                return gson.fromJson(
                        reader,
                        FeedResponseDto.class
                );
            }

        } catch (SocketTimeoutException e) {

            throw new IllegalStateException(
                    "Tempo limite de comunicacao "
                    + "com a NASA excedido."
            );

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Nao foi possivel conectar a API NASA. "
                    + "Verifique sua conexao com a internet."
            );

        } catch (JsonParseException e) {

            throw new IllegalStateException(
                    "A NASA retornou dados em formato invalido."
            );

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
