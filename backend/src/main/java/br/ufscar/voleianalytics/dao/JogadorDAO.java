package br.ufscar.voleianalytics.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufscar.voleianalytics.model.Jogador;

public interface JogadorDAO extends JpaRepository<Jogador, Long> {

    List<Jogador> findByInstituicaoIdAndAtivoTrueOrderByNumeroCamisa(Long instituicaoId);
}
