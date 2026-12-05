package br.ufscar.voleianalytics.controller.dto;

import br.ufscar.voleianalytics.model.Perfil;
import br.ufscar.voleianalytics.model.Usuario;

public record UsuarioDTO(Long id, String nome, String email, Perfil perfil, Long instituicaoId) {

    public static UsuarioDTO de(Usuario u) {
        return new UsuarioDTO(u.getId(), u.getNome(), u.getEmail(), u.getPerfil(),
                u.getInstituicao() == null ? null : u.getInstituicao().getId());
    }
}
