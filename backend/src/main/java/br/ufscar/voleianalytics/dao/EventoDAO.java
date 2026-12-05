package br.ufscar.voleianalytics.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufscar.voleianalytics.model.EventoEsportivo;
import br.ufscar.voleianalytics.model.RecursoNaoEncontradoException;

public interface EventoDAO extends JpaRepository<EventoEsportivo, Long> {

    List<EventoEsportivo> findByInstituicaoIdOrderByDataHoraDesc(Long instituicaoId);

    /** Nome usado nos diagramas de sequência. */
    default EventoEsportivo buscarPorId(Long id) {
        return findById(id).orElseThrow(
                () -> new RecursoNaoEncontradoException("Evento " + id + " não encontrado."));
    }

    default EventoEsportivo atualizar(EventoEsportivo evento) {
        return save(evento);
    }
}
