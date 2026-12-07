package io.github.orberyx.astrowatch.ui;

import java.util.List;

/**
 * CONTRATO entre a interface grafica e os dados.
 *
 * As telas (TelaPrincipal / TelaDetalhe) so conhecem esta interface.
 * O time do banco/DAO cria uma classe (ex.: AsteroideDAO) que implementa estes
 * tres metodos, e no Main troca UMA linha:
 *
 *     new AsteroideRepositorioMock()   ->   new AsteroideDAO()
 *
 * Nenhuma tela precisa ser alterada.
 */
interface AsteroideRepositorio {

    /**
     * Asteroides com aproximacao de HOJE ate hoje + 6 dias (7 dias no total,
     * que e o limite do endpoint /feed da NeoWs). Pode vir em qualquer ordem:
     * a tela ordena por data/hora.
     */
    List<Asteroide> listarProximos7Dias();

    /** true se o asteroide (pelo id da NASA) esta nos favoritos. */
    boolean isFavorito(String idAsteroide);

    /** Marca ou desmarca o asteroide como favorito. */
    void definirFavorito(String idAsteroide, boolean favorito);
}
