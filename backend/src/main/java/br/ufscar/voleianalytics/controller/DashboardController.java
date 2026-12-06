package br.ufscar.voleianalytics.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.ufscar.voleianalytics.controller.dto.DashboardDTO;
import br.ufscar.voleianalytics.dao.EstatisticaDAO;
import br.ufscar.voleianalytics.model.Estatistica;
import br.ufscar.voleianalytics.model.FiltrosDashboard;
import br.ufscar.voleianalytics.model.Perfil;
import br.ufscar.voleianalytics.model.PermissaoNegadaException;
import br.ufscar.voleianalytics.model.TipoEvento;
import br.ufscar.voleianalytics.model.Usuario;

/**
 * TR.09 - Filtros de busca no dashboard de desempenho (dono: Eduardo).
 * Dashboard simples da equipe (extensão do UC-10 / TR.05), somente leitura.
 * Segue o diagrama de sequência de projeto da TR.09.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final EstatisticaDAO estatisticaDAO;
    private final ControleDePermissao controleDePermissao;

    public DashboardController(EstatisticaDAO estatisticaDAO, ControleDePermissao controleDePermissao) {
        this.estatisticaDAO = estatisticaDAO;
        this.controleDePermissao = controleDePermissao;
    }

    /** aplicarFiltros(filtros): todos os filtros são opcionais; sem filtros, mostra todos os eventos encerrados. */
    @GetMapping
    @Transactional(readOnly = true)
    public DashboardDTO aplicarFiltros(@RequestHeader(ControleDePermissao.HEADER) Long usuarioId,
                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
                                       @RequestParam(required = false) String nomeAdversario,
                                       @RequestParam(required = false) TipoEvento tipoEvento) {
        Usuario usuario = controleDePermissao.exigirPerfil(usuarioId, Perfil.TREINADOR);
        if (usuario.getInstituicao() == null) {
            throw new PermissaoNegadaException("O Treinador precisa estar vinculado a uma instituição.");
        }

        FiltrosDashboard filtros = new FiltrosDashboard(dataInicio, dataFim, nomeAdversario, tipoEvento);
        filtros.validarPeriodo();

        List<Estatistica> estatisticas = estatisticaDAO.buscarPorFiltros(usuario.getInstituicao().getId(), filtros);
        return DashboardDTO.de(estatisticas);
    }
}
