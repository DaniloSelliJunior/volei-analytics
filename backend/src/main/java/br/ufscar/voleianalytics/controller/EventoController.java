package br.ufscar.voleianalytics.controller;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.ufscar.voleianalytics.controller.dto.EventoResumoDTO;
import br.ufscar.voleianalytics.dao.EventoDAO;

/**
 * Leitura de eventos, usada por várias user stories.
 * A criação de eventos (POST) é da TR.02 e entra aqui pelo dono da TR.02.
 */
@RestController
@RequestMapping("/api/eventos")
public class EventoController {

    private final EventoDAO eventoDAO;

    public EventoController(EventoDAO eventoDAO) {
        this.eventoDAO = eventoDAO;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<EventoResumoDTO> listar(@RequestParam(required = false) Long instituicaoId) {
        var eventos = instituicaoId == null
                ? eventoDAO.findAll()
                : eventoDAO.findByInstituicaoIdOrderByDataHoraDesc(instituicaoId);
        return eventos.stream().map(EventoResumoDTO::de).toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public EventoResumoDTO buscar(@PathVariable Long id) {
        return EventoResumoDTO.de(eventoDAO.buscarPorId(id));
    }
}
