package br.ufscar.voleianalytics.controller;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.ufscar.voleianalytics.controller.dto.ItemEscalacaoRequest;
import br.ufscar.voleianalytics.controller.dto.PainelEscalacaoDTO;
import br.ufscar.voleianalytics.controller.dto.SalvarEscalacaoRequest;
import br.ufscar.voleianalytics.dao.EscalacaoDAO;
import br.ufscar.voleianalytics.dao.EventoDAO;
import br.ufscar.voleianalytics.dao.JogadorDAO;
import br.ufscar.voleianalytics.model.Escalacao;
import br.ufscar.voleianalytics.model.EventoEsportivo;
import br.ufscar.voleianalytics.model.Jogador;
import br.ufscar.voleianalytics.model.Perfil;
import br.ufscar.voleianalytics.model.PermissaoNegadaException;
import br.ufscar.voleianalytics.model.RecursoNaoEncontradoException;
import br.ufscar.voleianalytics.model.RegraNegocioException;
import br.ufscar.voleianalytics.model.Usuario;
import jakarta.validation.Valid;

/**
 * TR.07 - Definir a escalação titular (6 jogadores) e o líbero antes de iniciar uma Partida (dono: André).
 */
@RestController
@RequestMapping("/api/eventos/{idEvento}/escalacao")
public class EscalacaoController {

    private final EventoDAO eventoDAO;
    private final JogadorDAO jogadorDAO;
    private final EscalacaoDAO escalacaoDAO;
    private final ControleDePermissao controleDePermissao;

    public EscalacaoController(EventoDAO eventoDAO,
                               JogadorDAO jogadorDAO,
                               EscalacaoDAO escalacaoDAO,
                               ControleDePermissao controleDePermissao) {
        this.eventoDAO = eventoDAO;
        this.jogadorDAO = jogadorDAO;
        this.escalacaoDAO = escalacaoDAO;
        this.controleDePermissao = controleDePermissao;
    }

    /** Carrega os jogadores ativos da instituição e a escalação atual da partida (se houver). */
    @GetMapping
    @Transactional(readOnly = true)
    public PainelEscalacaoDTO carregarJogadoresAtivos(@PathVariable Long idEvento,
                                                      @RequestHeader(ControleDePermissao.HEADER) Long usuarioId) {
        Usuario usuario = controleDePermissao.exigirPerfil(usuarioId, Perfil.TREINADOR);
        EventoEsportivo evento = eventoDAO.buscarPorId(idEvento);
        exigirMesmaInstituicao(usuario, evento);
        if (!evento.ehPartida()) {
            throw new RegraNegocioException("Somente Partidas possuem escalação.");
        }

        List<Jogador> jogadoresAtivos = jogadorDAO.findByInstituicaoIdAndAtivoTrueOrderByNumeroCamisa(
                evento.getInstituicao().getId());
        Escalacao escalacao = escalacaoDAO.findByEventoId(idEvento).orElse(null);
        return PainelEscalacaoDTO.de(evento, jogadoresAtivos, escalacao);
    }

    /** Define ou atualiza a escalação titular (6 posições obrigatórias + líbero opcional) da partida. */
    @PutMapping
    @Transactional
    public PainelEscalacaoDTO salvarEscalacao(@PathVariable Long idEvento,
                                              @RequestHeader(ControleDePermissao.HEADER) Long usuarioId,
                                              @Valid @RequestBody SalvarEscalacaoRequest request) {
        Usuario usuario = controleDePermissao.exigirPerfil(usuarioId, Perfil.TREINADOR);
        EventoEsportivo evento = eventoDAO.buscarPorId(idEvento);
        exigirMesmaInstituicao(usuario, evento);
        if (!evento.ehPartida()) {
            throw new RegraNegocioException("Somente Partidas possuem escalação.");
        }
        if (!evento.estaAberto()) {
            throw new RegraNegocioException("A partida não está Aberta. Escalação disponível apenas para leitura.");
        }

        List<Jogador> jogadoresAtivos = jogadorDAO.findByInstituicaoIdAndAtivoTrueOrderByNumeroCamisa(
                evento.getInstituicao().getId());
        if (jogadoresAtivos.size() < PainelEscalacaoDTO.MINIMO_JOGADORES_ATIVOS) {
            throw new RegraNegocioException(
                    "A instituição precisa ter pelo menos 6 jogadores ativos para definir a escalação.");
        }

        Escalacao escalacao = escalacaoDAO.findByEventoId(idEvento).orElseGet(() -> new Escalacao(evento));
        escalacao.limparItens();

        for (ItemEscalacaoRequest itemReq : request.itens()) {
            Jogador jogador = jogadorDAO.findById(itemReq.jogadorId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Jogador " + itemReq.jogadorId() + " não encontrado."));
            escalacao.adicionarItem(jogador, itemReq.posicaoQuadra());
        }

        boolean obrigatoriasOk = escalacao.posicoesObrigatoriasPreenchidas();
        boolean duplicado = escalacao.possuiJogadorDuplicado();
        if (!obrigatoriasOk) {
            throw new RegraNegocioException(
                    "Preencha todas as 6 posições obrigatórias de linha (Levantador, Oposto, Ponta 1, Ponta 2, Central 1 e Central 2).");
        }
        if (duplicado) {
            throw new RegraNegocioException("Um mesmo jogador não pode ocupar mais de uma posição na escalação.");
        }

        escalacao.atualizarDataDefinicao();
        escalacao = escalacaoDAO.salvar(escalacao);
        return PainelEscalacaoDTO.de(evento, jogadoresAtivos, escalacao);
    }

    private void exigirMesmaInstituicao(Usuario usuario, EventoEsportivo evento) {
        if (usuario.getInstituicao() == null
                || !usuario.getInstituicao().getId().equals(evento.getInstituicao().getId())) {
            throw new PermissaoNegadaException("Você só pode acessar eventos da sua própria instituição.");
        }
    }
}
