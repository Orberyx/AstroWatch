
package io.github.orberyx.astrowatch.database;

import io.github.orberyx.astrowatch.dao.AsteroideDAO;
import io.github.orberyx.astrowatch.dao.AproximacaoDAO;
import io.github.orberyx.astrowatch.model.Asteroide;
import io.github.orberyx.astrowatch.model.Aproximacao;

import java.time.LocalDate;
import java.util.List;

public class ConsultaDAOTest {

    public static void main(String[] args) throws Exception {

        AsteroideDAO asteroideDAO = new AsteroideDAO();
        AproximacaoDAO aproximacaoDAO = new AproximacaoDAO();

        Asteroide asteroide = new Asteroide();

        asteroide.setIdNasa("TESTE-CONSULTA-001");
        asteroide.setNome("Asteroide de Consulta");
        asteroide.setPotencialmentePerigoso(false);

        asteroideDAO.salvar(asteroide);

        LocalDate hoje = LocalDate.now();

        for (int dia : new int[]{0, 6, 7}) {

            Aproximacao aproximacao = new Aproximacao();

            aproximacao.setAsteroideId(asteroide.getIdNasa());
            aproximacao.setDataAproximacao(hoje.plusDays(dia));

            aproximacao.setDataAproximacaoCompleta(
                    hoje.plusDays(dia).atTime(12, 0)
            );

            aproximacao.setVelocidadeKmh(45000);
            aproximacao.setDistanciaKm(384400);
            aproximacao.setDistanciaLunar(1.0);
            aproximacao.setCorpoOrbitado("Earth");

            aproximacaoDAO.salvar(aproximacao);
        }

        List<Asteroide> lista =
                asteroideDAO.listarProximos7Dias();

        int encontrados = 0;
        int aproximacoes = 0;

        for (Asteroide a : lista) {

            if ("TESTE-CONSULTA-001".equals(a.getIdNasa())) {

                encontrados++;
                aproximacoes = a.getAproximacoes().size();

                System.out.println("Nome: " + a.getNome());

                for (Aproximacao p : a.getAproximacoes()) {
                    System.out.println(
                            "Data: " + p.getDataAproximacao()
                    );
                }
            }
        }

        if (encontrados == 1 && aproximacoes == 2) {
            System.out.println("TESTE APROVADO!");
        } else {
            throw new AssertionError("Falha na consulta!");
        }
    }
}
