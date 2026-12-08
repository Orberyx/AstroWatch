package io.github.orberyx.astrowatch.nasa;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import io.github.orberyx.astrowatch.model.Asteroide;
import io.github.orberyx.astrowatch.nasa.dto.AsteroideDto;
import io.github.orberyx.astrowatch.nasa.dto.FeedResponseDto;
import io.github.orberyx.astrowatch.nasa.mapper.AsteroideMapper;

public class NasaApiService {
    private static final String BASE_URL = "https://api.nasa.gov/neo/rest/v1/feed";
    private final String apiKey;
    private final AsteroideMapper mapper;

    public NasaApiService(String apiKey, AsteroideMapper mapper) {
        this.apiKey = apiKey;
        this.mapper = mapper;
    }

    private String buildUrl(LocalDate inicio, LocalDate fim) {
        return BASE_URL
                + "?start_date=" + inicio
                + "&end_date=" + fim
                + "&detailed=false"
                + "&api_key=" + apiKey;
    }

    public List<Asteroide> buscarAsteroides(LocalDate inicio, LocalDate fim) {
        String url = buildUrl(inicio, fim);
        FeedResponseDto feed = chamarApi(url);

        List<Asteroide> asteroides = new ArrayList<>();

        for (List<AsteroideDto> dtoList : feed.getAsteroidesPorData().values()) {
            for (AsteroideDto dto : dtoList) {asteroides.add(mapper.toAsteroide(dto));}
        }

        return asteroides;
    }

    private FeedResponseDto chamarApi(String url) {
        HttpURLConnection connection = null;
        try {
            URL requestUrl = new URL(url);
            connection = (HttpURLConnection) requestUrl.openConnection();
            connection.setRequestMethod("GET");

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder jsonString = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    jsonString.append(line);
                }
                Gson gson = new Gson();
                return gson.fromJson(jsonString.toString(), FeedResponseDto.class);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}

