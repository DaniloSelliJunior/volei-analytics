package br.ufscar.voleianalytics.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufscar.voleianalytics.model.Instituicao;

public interface InstituicaoDAO extends JpaRepository<Instituicao, Long> {
}
