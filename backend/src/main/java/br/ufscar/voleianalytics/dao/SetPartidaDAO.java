package br.ufscar.voleianalytics.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufscar.voleianalytics.model.SetPartida;

public interface SetPartidaDAO extends JpaRepository<SetPartida, Long> {

    /** Nome usado no diagrama de sequência da TR.10. */
    default SetPartida inserir(SetPartida set) {
        return save(set);
    }

    /** Nome usado no diagrama de sequência da TR.10. */
    default SetPartida atualizar(SetPartida set) {
        return save(set);
    }
}
