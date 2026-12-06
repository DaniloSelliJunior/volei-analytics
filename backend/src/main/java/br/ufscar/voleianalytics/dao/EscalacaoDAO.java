package br.ufscar.voleianalytics.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufscar.voleianalytics.model.Escalacao;

public interface EscalacaoDAO extends JpaRepository<Escalacao, Long> {

    Optional<Escalacao> findByEventoId(Long eventoId);

    /** Nome usado nos diagramas de classe e sequência da TR.07. */
    default Escalacao salvar(Escalacao escalacao) {
        return save(escalacao);
    }
}
