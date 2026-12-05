package br.ufscar.voleianalytics.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.ufscar.voleianalytics.controller.dto.UsuarioDTO;
import br.ufscar.voleianalytics.dao.UsuarioDAO;

/** Lista os usuários para o seletor "Entrar como" (o protótipo não tem login real). */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioDAO usuarioDAO;

    public UsuarioController(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    @GetMapping
    public List<UsuarioDTO> listar() {
        return usuarioDAO.findAll().stream().map(UsuarioDTO::de).toList();
    }
}
