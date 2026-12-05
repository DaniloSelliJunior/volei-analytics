package br.ufscar.voleianalytics.controller;

import java.util.Arrays;

import org.springframework.stereotype.Component;

import br.ufscar.voleianalytics.dao.UsuarioDAO;
import br.ufscar.voleianalytics.model.Perfil;
import br.ufscar.voleianalytics.model.PermissaoNegadaException;
import br.ufscar.voleianalytics.model.RecursoNaoEncontradoException;
import br.ufscar.voleianalytics.model.Usuario;

/**
 * "Controle de Permissão" da RNG-1, simplificado para o protótipo:
 * o front envia o header X-Usuario-Id com o usuário escolhido em "Entrar como".
 */
@Component
public class ControleDePermissao {

    public static final String HEADER = "X-Usuario-Id";

    private final UsuarioDAO usuarioDAO;

    public ControleDePermissao(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public Usuario exigirPerfil(Long usuarioId, Perfil... perfisPermitidos) {
        Usuario usuario = usuarioDAO.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário " + usuarioId + " não encontrado."));
        if (!Arrays.asList(perfisPermitidos).contains(usuario.getPerfil())) {
            throw new PermissaoNegadaException("O perfil " + usuario.getPerfil() + " não pode realizar esta ação.");
        }
        return usuario;
    }
}
