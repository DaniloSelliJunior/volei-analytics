package br.ufscar.voleianalytics.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufscar.voleianalytics.model.Estatistica;

public interface EstatisticaDAO extends JpaRepository<Estatistica, Long> {

    List<Estatistica> findByEventoId(Long eventoId);

    long countByEventoId(Long eventoId);
}
