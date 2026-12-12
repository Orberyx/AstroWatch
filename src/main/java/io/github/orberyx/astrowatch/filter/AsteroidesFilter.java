
package io.github.orberyx.astrowatch.filter;

import io.github.orberyx.astrowatch.model.Aproximacao;
import io.github.orberyx.astrowatch.model.Asteroide;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

public class AsteroidesFilter {

    public static List<Asteroide> filtrarPotencialmentePerigosos(List<Asteroide> asteroides) {
        return copiarLista(asteroides).stream()
                .filter(Asteroide::isPotencialmentePerigoso)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public static List<Asteroide> buscarPorNome(List<Asteroide> asteroides, String nome) {

        if (nome == null || nome.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String termo = nome.trim().toLowerCase(Locale.ROOT);

        return copiarLista(asteroides).stream()
                .filter(a -> a.getNome() != null)
                .filter(a -> a.getNome().toLowerCase(Locale.ROOT).contains(termo))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public static List<Asteroide> ordenarPorDiametro(List<Asteroide> asteroides) {

        List<Asteroide> resultado = copiarLista(asteroides);

        resultado.sort(
                Comparator.comparingDouble(Asteroide::getDiametroMaxKm)
        );

        return resultado;
    }

    public static List<Asteroide> ordenarPorDistancia(List<Asteroide> asteroides) {

        List<Asteroide> resultado = copiarLista(asteroides);

        resultado.sort(Comparator.comparingDouble(a ->
                obterAproximacaoRelevante(a)
                        .map(Aproximacao::getDistanciaKm)
                        .orElse(Double.MAX_VALUE)
        ));

        return resultado;
    }

    public static List<Asteroide> ordenarPorVelocidade(List<Asteroide> asteroides) {

        List<Asteroide> resultado = copiarLista(asteroides);

        resultado.sort(Comparator.comparingDouble(a ->
                obterAproximacaoRelevante(a)
                        .map(Aproximacao::getVelocidadeKmh)
                        .orElse(Double.MAX_VALUE)
        ));

        return resultado;
    }

    public static List<Asteroide> ordenarPorDataAproximacao(List<Asteroide> asteroides) {

        List<Asteroide> resultado = copiarLista(asteroides);

        resultado.sort(Comparator.comparing(a ->
                obterAproximacaoRelevante(a)
                        .map(Aproximacao::getDataAproximacao)
                        .orElse(LocalDate.MAX)
        ));

        return resultado;
    }

    private static List<Asteroide> copiarLista(List<Asteroide> asteroides) {

        if (asteroides == null) {
            return new ArrayList<>();
        }

        return asteroides.stream()
                .filter(a -> a != null)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private static Optional<Aproximacao> obterAproximacaoRelevante(Asteroide asteroide) {

        List<Aproximacao> aproximacoes = asteroide.getAproximacoes();

        if (aproximacoes == null || aproximacoes.isEmpty()) {
            return Optional.empty();
        }

        LocalDate hoje = LocalDate.now();

        Optional<Aproximacao> proxima = aproximacoes.stream()
                .filter(a -> a != null)
                .filter(a -> a.getDataAproximacao() != null)
                .filter(a -> !a.getDataAproximacao().isBefore(hoje))
                .min(Comparator.comparing(Aproximacao::getDataAproximacao));

        if (proxima.isPresent()) {
            return proxima;
        }

        return aproximacoes.stream()
                .filter(a -> a != null)
                .filter(a -> a.getDataAproximacao() != null)
                .max(Comparator.comparing(Aproximacao::getDataAproximacao));
    }
}
