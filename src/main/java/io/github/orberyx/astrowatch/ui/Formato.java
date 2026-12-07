package io.github.orberyx.astrowatch.ui;

import java.text.NumberFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatacao de numeros e datas em portugues do Brasil. */
final class Formato {

    static final double DISTANCIA_LUNAR_KM = 384400.0;

    private static final Locale BR = new Locale("pt", "BR");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DIA_MES = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter DIA_HORA = DateTimeFormatter.ofPattern("dd/MM HH:mm");
    private static final DateTimeFormatter DATA_LONGA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Formato() { }

    static String dataHora(LocalDateTime d) { return DATA_HORA.format(d); }

    static String diaMes(LocalDate d) { return DIA_MES.format(d); }

    static String diaHora(LocalDateTime d) { return DIA_HORA.format(d); }

    static String data(LocalDate d) { return DATA_LONGA.format(d); }

    static String inteiro(double v) {
        return NumberFormat.getIntegerInstance(BR).format(Math.round(v));
    }

    static String decimal(double v, int casas) {
        NumberFormat nf = NumberFormat.getNumberInstance(BR);
        nf.setMinimumFractionDigits(casas);
        nf.setMaximumFractionDigits(casas);
        return nf.format(v);
    }

    static String velocidade(double kmh) { return inteiro(kmh) + " km/h"; }

    static String distancia(double km) { return inteiro(km) + " km"; }

    static String diametro(double minM, double maxM) {
        return inteiro(minM) + " – " + inteiro(maxM) + " m";
    }

    /** Ex.: "em 2h 15min", "em 3d 4h" ou "já passou". */
    static String contagem(LocalDateTime alvo, LocalDateTime agora) {
        Duration d = Duration.between(agora, alvo);
        if (d.isNegative() || d.isZero()) {
            return "já passou";
        }
        long dias = d.toDays();
        long horas = d.toHours() % 24;
        long minutos = d.toMinutes() % 60;
        if (dias > 0) {
            return "em " + dias + "d " + horas + "h";
        }
        if (horas > 0) {
            return "em " + horas + "h " + minutos + "min";
        }
        return "em " + Math.max(1, minutos) + " min";
    }
}
