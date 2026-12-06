package br.ufscar.voleianalytics.controller;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.ufscar.voleianalytics.controller.dto.AcaoRegistradaDTO;
import br.ufscar.voleianalytics.controller.dto.PainelEstatisticasDTO;
import br.ufscar.voleianalytics.controller.dto.RegistrarAcaoRequest;
import br.ufscar.voleianalytics.dao.EstatisticaDAO;
import br.ufscar.voleianalytics.dao.EventoDAO;
import br.ufscar.voleianalytics.dao.JogadorDAO;
import br.ufscar.voleianalytics.dao.LogSistemaDAO;
import br.ufscar.voleianalytics.model.Estatistica;
import br.ufscar.voleianalytics.model.EventoEsportivo;
import br.ufscar.voleianalytics.model.Jogador;
import br.ufscar.voleianalytics.model.Perfil;
import br.ufscar.voleianalytics.model.PermissaoNegadaException;
import br.ufscar.voleianalytics.model.RecursoNaoEncontradoException;
import br.ufscar.voleianalytics.model.RegraNegocioException;
import br.ufscar.voleianalytics.model.SetPartida;
import br.ufscar.voleianalytics.model.TipoLog;
import br.ufscar.voleianalytics.model.Usuario;
import jakarta.validation.Valid;

/**
 * TR.03 - Registrar e atualizar estatísticas dos jogadores durante um evento esportivo (dono: Hugo).
 * Segue o diagrama de sequência de projeto da TR.03.
 */
@RestController
@RequestMapping("/api/eventos/{idEvento}/estatisticas")
public class EstatisticaController {

    private final EventoDAO eventoDAO;
    private final JogadorDAO jogadorDAO;
    private final EstatisticaDAO estatisticaDAO;
    private final LogSistemaDAO logSistemaDAO;
    private final ControleDePermissao controleDePermissao;

    public EstatisticaController(EventoDAO eventoDAO,
                                 JogadorDAO jogadorDAO,
                                 EstatisticaDAO estatisticaDAO,
                                 LogSistemaDAO logSistemaDAO,
                                 ControleDePermissao controleDePermissao) {
        this.eventoDAO = eventoDAO;
        this.jogadorDAO = jogadorDAO;
        this.estatisticaDAO = estatisticaDAO;
        this.logSistemaDAO = logSistemaDAO;
        this.controleDePermissao = controleDePermissao;
    }

    /** Carrega o painel de estatísticas do evento (set em andamento em Partidas, ou geral em Treinos). */
    @GetMapping
    @Transactional(readOnly = true)
    public PainelEstatisticasDTO obterPainel(@PathVariable Long idEvento,
                                             @RequestHeader(ControleDePermissao.HEADER) Long usuarioId) {
        Usuario usuario = controleDePermissao.exigirPerfil(usuarioId, Perfil.TREINADOR, Perfil.AUXILIAR_TECNICO);
        EventoEsportivo evento = eventoDAO.buscarPorId(idEvento);
        exigirMesmaInstituicao(usuario, evento);

        List<Jogador> elenco = jogadorDAO.findByInstituicaoIdAndAtivoTrueOrderByNumeroCamisa(
                evento.getInstituicao().getId());

        SetPartida setAtual = evento.ehPartida() ? evento.obterSetEmAndamento() : null;
        List<Estatistica> estatisticas;
        if (evento.ehPartida()) {
            estatisticas = (setAtual != null)
                    ? estatisticaDAO.findByEventoIdAndSetId(idEvento, setAtual.getId())
                    : List.of();
        } else {
            estatisticas = estatisticaDAO.findByEventoIdAndSetIsNull(idEvento);
        }

        return PainelEstatisticasDTO.de(evento, setAtual, elenco, estatisticas);
    }

    /** registrarAcao(idEvento, idJogador, fundamento, classificacao, delta, usuarioLogado). */
    @PostMapping("/acoes")
    @Transactional
    public AcaoRegistradaDTO registrarAcao(@PathVariable Long idEvento,
                                           @RequestHeader(ControleDePermissao.HEADER) Long usuarioId,
                                           @Valid @RequestBody RegistrarAcaoRequest req) {
        Usuario usuarioLogado = controleDePermissao.exigirPerfil(usuarioId, Perfil.TREINADOR, Perfil.AUXILIAR_TECNICO);
        EventoEsportivo evento = eventoDAO.buscarPorId(idEvento);
        exigirMesmaInstituicao(usuarioLogado, evento);

        if (!evento.estaAberto()) {
            throw new RegraNegocioException("Evento disponível apenas para leitura.");
        }

        SetPartida setAtual = null;
        if (evento.ehPartida()) {
            setAtual = evento.obterSetEmAndamento();
            if (setAtual == null) {
                throw new RegraNegocioException(
                        "Não há set em andamento nesta partida. Inicie um set na tela de Sets (TR.10) antes de registrar estatísticas.");
            }
        }

        Jogador jogador = jogadorDAO.findById(req.idJogador())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Jogador " + req.idJogador() + " não encontrado."));
        if (!jogador.getInstituicao().getId().equals(evento.getInstituicao().getId())) {
            throw new PermissaoNegadaException("O jogador não pertence à instituição deste evento.");
        }

        Estatistica estat = estatisticaDAO.buscarOuCriar(
                evento, setAtual, jogador, req.fundamento(), req.classificacao());
        estat.atualizarContador(req.delta());
        estatisticaDAO.save(estat);

        String acao = req.delta() >= 0 ? "ESTATISTICA_INCREMENTADA" : "ESTATISTICA_DECREMENTADA";
        String descricao = String.format(
                "Evento #%d%s | Jogador #%d (%s) | %s/%s | delta=%+d -> novoValor=%d",
                evento.getId(),
                setAtual != null ? " (Set " + setAtual.getNumero() + ")" : " (Treino)",
                jogador.getId(),
                jogador.getNome(),
                req.fundamento(),
                req.classificacao(),
                req.delta(),
                estat.getQuantidade()
        );
        logSistemaDAO.registrar(TipoLog.SISTEMA, usuarioLogado, acao, descricao);

        return AcaoRegistradaDTO.de(estat);
    }

    private void exigirMesmaInstituicao(Usuario usuario, EventoEsportivo evento) {
        if (usuario.getInstituicao() == null
                || !usuario.getInstituicao().getId().equals(evento.getInstituicao().getId())) {
            throw new PermissaoNegadaException("Você só pode acessar eventos da sua própria instituição.");
        }
    }
}