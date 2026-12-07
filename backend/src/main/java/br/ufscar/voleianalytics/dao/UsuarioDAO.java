package br.ufscar.voleianalytics.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufscar.voleianalytics.model.Usuario;

public interface UsuarioDAO extends JpaRepository<Usuario, Long> {

    // ---------- TR.01: cadastro de jogadores (a conta de login do jogador é um Usuario) ----------

    boolean existsByEmailIgnoreCase(String email);

    /** TR.01 RN-2: o e-mail é único na plataforma inteira. */
    default boolean existeEmail(String email) {
        return existsByEmailIgnoreCase(email.trim());
    }

    default Usuario inserir(Usuario usuario) {
        return save(usuario);
    }

    default void excluir(Usuario usuario) {
        delete(usuario);
    }
}
