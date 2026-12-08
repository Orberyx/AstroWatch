
package io.github.orberyx.astrowatch.database;

import io.github.orberyx.astrowatch.dao.AsteroideDAO;
import io.github.orberyx.astrowatch.dao.AproximacaoDAO;
import io.github.orberyx.astrowatch.model.Asteroide;
import io.github.orberyx.astrowatch.model.Aproximacao;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DAOTest {

    public static void main(String[] args) throws Exception {

        Asteroide asteroide = new Asteroide();

        asteroide.setIdNasa("TESTE-DAO-001");
        asteroide.setNome("Asteroide de Teste");
        asteroide.setDiametroMinKm(0.5);
        asteroide.setDiametroMaxKm(1.2);
        asteroide.setMagnitudeAbsoluta(22.5);
        asteroide.setPotencialmentePerigoso(false);
        asteroide.setObjetoSentry(false);
        asteroide.setNasaJplUrl("https://www.nasa.gov");

        AsteroideDAO asteroideDAO = new AsteroideDAO();

        asteroideDAO.salvar(asteroide);

        System.out.println("Asteroide salvo com sucesso!");

        Aproximacao aproximacao = new Aproximacao();

        aproximacao.setAsteroideId(asteroide.getIdNasa());
        aproximacao.setDataAproximacao(
                LocalDate.of(2026, 12, 8)
        );
        aproximacao.setDataAproximacaoCompleta(
                LocalDateTime.of(2026, 12, 8, 12, 0)
        );
        aproximacao.setVelocidadeKmh(45000);
        aproximacao.setDistanciaKm(384400);
        aproximacao.setDistanciaLunar(1.0);
        aproximacao.setCorpoOrbitado("Earth");

        AproximacaoDAO aproximacaoDAO = new AproximacaoDAO();

        aproximacaoDAO.salvar(aproximacao);

        System.out.println("Aproximacao salva com sucesso!");

        asteroide.setNome("Asteroide Atualizado");
        aproximacao.setVelocidadeKmh(50000);

        asteroideDAO.salvar(asteroide);
        aproximacaoDAO.salvar(aproximacao);

        System.out.println("Comandos de atualizacao executados!");
    }
}
