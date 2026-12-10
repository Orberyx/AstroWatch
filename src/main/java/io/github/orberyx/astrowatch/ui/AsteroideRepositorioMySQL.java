package io.github.orberyx.astrowatch.ui;

import io.github.orberyx.astrowatch.dao.AsteroideDAO;
import io.github.orberyx.astrowatch.dao.FavoritoDAO;
import io.github.orberyx.astrowatch.model.Aproximacao;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class AsteroideRepositorioMySQL
        implements AsteroideRepositorio {

    private final AsteroideDAO asteroideDAO =
            new AsteroideDAO();

    private final FavoritoDAO favoritoDAO =
            new FavoritoDAO();

    private final int usuarioId;

    private Set<String> favoritos;

    public AsteroideRepositorioMySQL(int usuarioId) {

        if (usuarioId <= 0) {

            throw new IllegalArgumentException(
                    "ID de usuario invalido."
            );
        }

        this.usuarioId = usuarioId;
    }

    private void carregarFavoritos()
            throws SQLException {

        favoritos = favoritoDAO.listarIdsFavoritos(
                usuarioId
        );
    }

    private void garantirFavoritosCarregados()
            throws SQLException {

        if (favoritos == null) {
            carregarFavoritos();
        }
    }

    @Override
    public List<Asteroide> listarProximos7Dias() {

        List<Asteroide> resultado = new ArrayList<>();

        try {

            carregarFavoritos();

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

            garantirFavoritosCarregados();

            return favoritos.contains(idAsteroide);

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Erro ao consultar favoritos.", e
            );
        }
    }

    @Override
    public void definirFavorito(
            String idAsteroide,
            boolean favorito
    ) {

        try {

            garantirFavoritosCarregados();

            favoritoDAO.definirFavorito(
                    usuarioId,
                    idAsteroide,
                    favorito
            );

            if (favorito) {

                favoritos.add(idAsteroide);

            } else {

                favoritos.remove(idAsteroide);
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Erro ao modificar favorito.", e
            );
        }
    }
}
