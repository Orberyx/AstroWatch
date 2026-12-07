package io.github.orberyx.astrowatch.dao;

import io.github.orberyx.astrowatch.database.DatabaseConnection;
import io.github.orberyx.astrowatch.model.Asteroide;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import io.github.orberyx.astrowatch.model.Aproximacao;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class AsteroideDAO {

    public void salvar(Asteroide asteroide) throws SQLException {


        String sql = "INSERT INTO asteroide ("
                + "id_nasa, "
                + "nome, "
                + "diametro_min_km, "
                + "diametro_max_km, "
                + "magnitude_absoluta, "
                + "potencialmente_perigoso, "
                + "nasa_jpl_url, "
                + "objeto_sentry"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "nome = VALUES(nome), "
                + "diametro_min_km = VALUES(diametro_min_km), "
                + "diametro_max_km = VALUES(diametro_max_km), "
                + "magnitude_absoluta = VALUES(magnitude_absoluta), "
                + "potencialmente_perigoso = VALUES(potencialmente_perigoso), "
                + "nasa_jpl_url = VALUES(nasa_jpl_url), "
                + "objeto_sentry = VALUES(objeto_sentry)";


        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, asteroide.getIdNasa());
            statement.setString(2, asteroide.getNome());
            statement.setDouble(3, asteroide.getDiametroMinKm());
            statement.setDouble(4, asteroide.getDiametroMaxKm());
            statement.setDouble(5, asteroide.getMagnitudeAbsoluta());
            statement.setBoolean(6, asteroide.isPotencialmentePerigoso());
            statement.setString(7, asteroide.getNasaJplUrl());
            statement.setBoolean(8, asteroide.isObjetoSentry());

            statement.executeUpdate();
        }
    }

    public List<Asteroide> listarProximos7Dias()
            throws SQLException {

        String sql = "SELECT a.*, p.* "
                + "FROM asteroide a "
                + "INNER JOIN aproximacao p "
                + "ON a.id_nasa = p.asteroide_id "
                + "WHERE p.data_aproximacao BETWEEN ? AND ? "
                + "ORDER BY p.data_aproximacao, "
                + "p.data_aproximacao_completa";

        Map<String, Asteroide> asteroides =
                new LinkedHashMap<>();

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            LocalDate hoje = LocalDate.now();

            statement.setDate(1, java.sql.Date.valueOf(hoje));

            statement.setDate(2, java.sql.Date.valueOf(
                    hoje.plusDays(6)
            ));

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    String id = rs.getString("id_nasa");

                    Asteroide asteroide = asteroides.get(id);

                    if (asteroide == null) {

                        asteroide = new Asteroide();

                        asteroide.setIdNasa(id);
                        asteroide.setNome(rs.getString("nome"));

                        asteroide.setDiametroMinKm(
                                rs.getDouble("diametro_min_km")
                        );

                        asteroide.setDiametroMaxKm(
                                rs.getDouble("diametro_max_km")
                        );

                        asteroide.setMagnitudeAbsoluta(
                                rs.getDouble("magnitude_absoluta")
                        );

                        asteroide.setPotencialmentePerigoso(
                                rs.getBoolean("potencialmente_perigoso")
                        );

                        asteroide.setObjetoSentry(
                                rs.getBoolean("objeto_sentry")
                        );

                        asteroide.setNasaJplUrl(
                                rs.getString("nasa_jpl_url")
                        );

                        asteroide.setAproximacoes(
                                new ArrayList<Aproximacao>()
                        );

                        asteroides.put(id, asteroide);
                    }

                    Aproximacao aproximacao = new Aproximacao();

                    aproximacao.setAsteroideId(id);

                    aproximacao.setDataAproximacao(
                            rs.getDate("data_aproximacao").toLocalDate()
                    );

                    Timestamp dataCompleta =
                            rs.getTimestamp("data_aproximacao_completa");

                    if (dataCompleta != null) {
                        aproximacao.setDataAproximacaoCompleta(
                                dataCompleta.toLocalDateTime()
                        );
                    }

                    aproximacao.setVelocidadeKmh(
                            rs.getDouble("velocidade_kmh")
                    );

                    aproximacao.setDistanciaKm(
                            rs.getDouble("distancia_km")
                    );

                    aproximacao.setDistanciaLunar(
                            rs.getDouble("distancia_lunar")
                    );

                    aproximacao.setCorpoOrbitado(
                            rs.getString("corpo_orbitado")
                    );

                    asteroide.getAproximacoes().add(aproximacao);
                }
            }
        }

        return new ArrayList<>(asteroides.values());
    }

}
