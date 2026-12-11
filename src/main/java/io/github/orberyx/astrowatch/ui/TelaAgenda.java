package io.github.orberyx.astrowatch.ui;

import io.github.orberyx.agenda.controller.AgendaController;
import io.github.orberyx.agenda.dao.ContatoDAO;
import io.github.orberyx.agenda.database.Conexao;
import io.github.orberyx.agenda.database.DatabaseSetupDialog;
import io.github.orberyx.agenda.ui.AgendaView;

import javafx.scene.Node;

final class TelaAgenda {

    private static final Conexao conexao = new Conexao();

    private TelaAgenda() {
    }

    static Node criar(Runnable voltar) {

        if (!DatabaseSetupDialog.preparar(conexao)) {
            return null;
        }

        ContatoDAO dao = new ContatoDAO(conexao);

        AgendaController controller =
                new AgendaController(dao);

        return AgendaView.criar(controller, voltar);
    }
}
