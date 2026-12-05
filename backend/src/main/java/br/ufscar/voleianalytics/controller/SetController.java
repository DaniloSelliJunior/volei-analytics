package br.ufscar.voleianalytics.controller;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.ufscar.voleianalytics.controller.dto.EncerrarSetRequest;
import br.ufscar.voleianalytics.controller.dto.PainelSetsDTO;
import br.ufscar.voleianalytics.dao.EventoDAO;
import br.ufscar.voleianalytics.dao.SetPartidaDAO;
import br.ufscar.voleianalytics.model.EventoEsportivo;
import br.ufscar.voleianalytics.model.Perfil;
import br.ufscar.voleianalytics.model.RegraNegocioException;
import br.ufscar.voleianalytics.model.SetPartida;
import jakarta.validation.Valid;

/**
 * TR.10 - Gerenciar o andamento dos sets (dono: Danilo).
 * Segue o diagrama de sequência de projeto da TR.10 (Sprint 3).
 */
@RestController
@RequestMapping("/api/eventos/{idEvento}/sets")
public class SetController {

    private final EventoDAO eventoDAO;
    private final SetPartidaDAO setPartidaDAO;
    private final ControleDePermissao controleDePermissao;

    public SetController(EventoDAO eventoDAO, SetPartidaDAO setPartidaDAO, ControleDePermissao controleDePermissao) {
        this.eventoDAO = eventoDAO;
        this.setPartidaDAO = setPartidaDAO;
        this.controleDePermissao = controleDePermissao;
    }

    /** Painel de sets da partida (leitura). */
    @GetMapping
    @Transactional(readOnly = true)
    public PainelSetsDTO listar(@PathVariable Long idEvento) {
        return PainelSetsDTO.de(eventoDAO.buscarPorId(idEvento));
    }

    /** iniciarSet(idEvento): cria o próximo set com status "Em andamento". */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public PainelSetsDTO iniciarSet(@PathVariable Long idEvento,
                                    @RequestHeader(ControleDePermissao.HEADER) Long usuarioId) {
        controleDePermissao.exigirPerfil(usuarioId, Perfil.TREINADOR);
        EventoEsportivo evento = eventoDAO.buscarPorId(idEvento);
        boolean aberto = evento.estaAberto();
        SetPartida setAtual = evento.obterSetEmAndamento();
        boolean concluido = evento.formatoConcluido();

        if (!aberto) {
            throw new RegraNegocioException("A partida não está Aberta.");
        }
        if (setAtual != null) {
            throw new RegraNegocioException("Já existe um set em andamento. Encerre-o antes de iniciar outro.");
        }
        if (concluido) {
            throw new RegraNegocioException("O formato de disputa já foi atingido. Não é possível iniciar outro set.");
        }

        SetPartida novoSet = evento.criarProximoSet();
        setPartidaDAO.inserir(novoSet);
        return PainelSetsDTO.de(evento);
    }

    /** encerrarSet(idEvento, pe, pa): registra o placar do set em andamento e o encerra. */
    @PostMapping("/encerrar")
    @Transactional
    public PainelSetsDTO encerrarSet(@PathVariable Long idEvento,
                                     @RequestHeader(ControleDePermissao.HEADER) Long usuarioId,
                                     @Valid @RequestBody EncerrarSetRequest placar) {
        controleDePermissao.exigirPerfil(usuarioId, Perfil.TREINADOR);
        EventoEsportivo evento = eventoDAO.buscarPorId(idEvento);
        boolean aberto = evento.estaAberto();
        SetPartida setAtual = evento.obterSetEmAndamento();

        if (!aberto || setAtual == null) {
            throw new RegraNegocioException("Não há set em andamento para encerrar nesta partida.");
        }

        setAtual.encerrar(placar.pontosEquipe(), placar.pontosAdversario());
        setPartidaDAO.atualizar(setAtual);
        return PainelSetsDTO.de(evento);
    }
}
