package io.github.orberyx.astrowatch.ui;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Dados DE EXEMPLO para a interface funcionar antes do banco/NASA ficarem prontos.
 * Gera sempre os mesmos asteroides (semente fixa), com datas relativas a hoje.
 * Quando o DAO existir, este arquivo pode ser apagado.
 */
final class AsteroideRepositorioMock implements AsteroideRepositorio {

    private static final double DISTANCIA_LUNAR_KM = 384400.0;

    private final List<Asteroide> dados = new ArrayList<Asteroide>();
    private final Set<String> favoritos = new HashSet<String>();

    AsteroideRepositorioMock() {
        Random r = new Random(2026);
        LocalDate hoje = LocalDate.now();
        LocalDateTime agora = LocalDateTime.now();
        String letras = "ABCDEFGHJKLMNOPQRSTUVWXYZ";

        for (int i = 0; i < 32; i++) {
            LocalDateTime quando;
            if (i == 0) {
                // garante um "proximo a passar" em breve
                quando = agora.plusMinutes(95);
            } else if (i < 5) {
                quando = hoje.atTime(r.nextInt(24), r.nextInt(60));
            } else {
                quando = hoje.plusDays(r.nextInt(7)).atTime(r.nextInt(24), r.nextInt(60));
            }

            boolean perigoso = r.nextInt(100) < 18;
            double diametroMin = perigoso ? 150 + r.nextInt(600) : 8 + r.nextInt(180);
            double diametroMax = diametroMin * (1.2 + r.nextDouble() * 1.2);
            double lunares = perigoso ? 2 + r.nextDouble() * 18 : 3 + r.nextDouble() * 60;
            double velocidadeKmS = 5 + r.nextDouble() * 35;
            double magnitude = perigoso ? 18 + r.nextDouble() * 4 : 21 + r.nextDouble() * 6;

            int ano = 2019 + r.nextInt(8);
            String nome = "(" + ano + " " + letras.charAt(r.nextInt(letras.length()))
                    + letras.charAt(r.nextInt(letras.length())) + (1 + r.nextInt(48)) + ")";
            String id = String.valueOf(3000000 + r.nextInt(900000));

            dados.add(new Asteroide(id, nome, quando, velocidadeKmS * 3600.0,
                    lunares * DISTANCIA_LUNAR_KM, diametroMin, diametroMax, magnitude,
                    perigoso, "https://ssd.jpl.nasa.gov/tools/sbdb_lookup.html#/?sstr=" + id));
        }

        Collections.sort(dados, new Comparator<Asteroide>() {
            @Override
            public int compare(Asteroide a, Asteroide b) {
                return a.getDataHora().compareTo(b.getDataHora());
            }
        });
    }

    @Override
    public List<Asteroide> listarProximos7Dias() {
        return new ArrayList<Asteroide>(dados);
    }

    @Override
    public boolean isFavorito(String idAsteroide) {
        return favoritos.contains(idAsteroide);
    }

    @Override
    public void definirFavorito(String idAsteroide, boolean favorito) {
        if (favorito) {
            favoritos.add(idAsteroide);
        } else {
            favoritos.remove(idAsteroide);
        }
    }
}
