package br.ufscar.voleianalytics.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufscar.voleianalytics.model.Usuario;

public interface UsuarioDAO extends JpaRepository<Usuario, Long> {
}
