package io.github.orberyx.astrowatch.ui;

import java.time.LocalDateTime;

/**
 * Modelo de um asteroide (uma aproximacao da Terra).
 * Os campos vem do JSON da NASA (API NeoWs):
 *   id                                              -> id
 *   name                                            -> nome
 *   absolute_magnitude_h                            -> magnitudeAbsoluta
 *   estimated_diameter.meters.estimated_diameter_min/max -> diametroMinM / diametroMaxM
 *   is_potentially_hazardous_asteroid               -> perigoso
 *   close_approach_data[0].close_approach_date_full -> dataHora
 *   close_approach_data[0].relative_velocity.kilometers_per_hour -> velocidadeKmH
 *   close_approach_data[0].miss_distance.kilometers -> distanciaKm
 *   nasa_jpl_url                                    -> nasaUrl
 */
final class Asteroide {

    private final String id;
    private final String nome;
    private final LocalDateTime dataHora;
    private final double velocidadeKmH;
    private final double distanciaKm;
    private final double diametroMinM;
    private final double diametroMaxM;
    private final double magnitudeAbsoluta;
    private final boolean perigoso;
    private final String nasaUrl;

    Asteroide(String id, String nome, LocalDateTime dataHora, double velocidadeKmH,
              double distanciaKm, double diametroMinM, double diametroMaxM,
              double magnitudeAbsoluta, boolean perigoso, String nasaUrl) {
        this.id = id;
        this.nome = nome;
        this.dataHora = dataHora;
        this.velocidadeKmH = velocidadeKmH;
        this.distanciaKm = distanciaKm;
        this.diametroMinM = diametroMinM;
        this.diametroMaxM = diametroMaxM;
        this.magnitudeAbsoluta = magnitudeAbsoluta;
        this.perigoso = perigoso;
        this.nasaUrl = nasaUrl;
    }

    String getId() { return id; }
    String getNome() { return nome; }
    LocalDateTime getDataHora() { return dataHora; }
    double getVelocidadeKmH() { return velocidadeKmH; }
    double getDistanciaKm() { return distanciaKm; }
    double getDiametroMinM() { return diametroMinM; }
    double getDiametroMaxM() { return diametroMaxM; }
    double getMagnitudeAbsoluta() { return magnitudeAbsoluta; }
    boolean isPerigoso() { return perigoso; }
    String getNasaUrl() { return nasaUrl; }

    double getDiametroMedioM() { return (diametroMinM + diametroMaxM) / 2.0; }
}
