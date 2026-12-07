
package io.github.orberyx.astrowatch.ui;

import io.github.orberyx.astrowatch.dao.AsteroideDAO;
import io.github.orberyx.astrowatch.dao.FavoritoDAO;
import io.github.orberyx.astrowatch.model.Aproximacao;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AsteroideRepositorioMySQL
        implements AsteroideRepositorio {

    private final AsteroideDAO asteroideDAO =
            new AsteroideDAO();

    private final FavoritoDAO favoritoDAO =
            new FavoritoDAO();

    private final int usuarioId;

    public AsteroideRepositorioMySQL(int usuarioId) {

        if (usuarioId <= 0) {
            throw new IllegalArgumentException(
                    "ID de usuario invalido."
            );
        }

        this.usuarioId = usuarioId;
    }

    @Override
    public List<Asteroide> listarProximos7Dias() {

        List<Asteroide> resultado = new ArrayList<>();

        try {

            for (io.github.orberyx.astrowatch.model.Asteroide a
                    : asteroideDAO.listarProximos7Dias()) {

                for (Aproximacao p : a.getAproximacoes()) {

                    if (p.getDataAproximacaoCompleta() == null) {
                        continue;
                    }

                    resultado.add(new Asteroide(
                            a.getIdNasa(),
                            a.getNome(),
                            p.getDataAproximacaoCompleta(),
                            p.getVelocidadeKmh(),
                            p.getDistanciaKm(),
                            a.getDiametroMinKm() * 1000,
                            a.getDiametroMaxKm() * 1000,
                            a.getMagnitudeAbsoluta(),
                            a.isPotencialmentePerigoso(),
                            a.getNasaJplUrl()
                    ));
                }
            }

            return resultado;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erro ao consultar asteroides.", e
            );
        }
    }

    @Override
    public boolean isFavorito(String idAsteroide) {

        try {
            return favoritoDAO.isFavorito(
                    usuarioId, idAsteroide
            );
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erro ao consultar favorito.", e
            );
        }
    }

    @Override
    public void definirFavorito(
            String idAsteroide, boolean favorito
    ) {

        try {
            favoritoDAO.definirFavorito(
                    usuarioId, idAsteroide, favorito
            );
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erro ao modificar favorito.", e
            );
        }
    }
}
