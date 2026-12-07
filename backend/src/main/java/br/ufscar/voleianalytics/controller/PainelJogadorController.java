package br.ufscar.voleianalytics.controller;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.ufscar.voleianalytics.controller.dto.PainelJogadorDTO;
import br.ufscar.voleianalytics.dao.EstatisticaDAO;
import br.ufscar.voleianalytics.dao.JogadorDAO;
import br.ufscar.voleianalytics.dao.LogSistemaDAO;
import br.ufscar.voleianalytics.model.Estatistica;
import br.ufscar.voleianalytics.model.Jogador;
import br.ufscar.voleianalytics.model.Perfil;
import br.ufscar.voleianalytics.model.PermissaoNegadaException;
import br.ufscar.voleianalytics.model.TipoLog;
import br.ufscar.voleianalytics.model.Usuario;

/**
 * J.01 - Painel de estatísticas individuais e médias da equipe (dono: Felipe).
 * Implementa o caso de uso UC-11. Somente leitura (RN-2) e o jogador só vê o próprio
 * painel; tentar abrir o de outro jogador é bloqueado e registrado no log de segurança (RN-3).
 */
@RestController
@RequestMapping("/api/jogadores")
public class PainelJogadorController {

    private final EstatisticaDAO estatisticaDAO;
    private final JogadorDAO jogadorDAO;
    private final LogSistemaDAO logSistemaDAO;
    private final ControleDePermissao controleDePermissao;

    public PainelJogadorController(EstatisticaDAO estatisticaDAO, JogadorDAO jogadorDAO,
                                   LogSistemaDAO logSistemaDAO, ControleDePermissao controleDePermissao) {
        this.estatisticaDAO = estatisticaDAO;
        this.jogadorDAO = jogadorDAO;
        this.logSistemaDAO = logSistemaDAO;
        this.controleDePermissao = controleDePermissao;
    }

    /** obterMeuPainel(usuarioId): resolve o jogador do usuário logado e monta o painel dele. */
    @GetMapping("/eu/painel")
    @Transactional(readOnly = true)
    public PainelJogadorDTO obterMeuPainel(@RequestHeader(ControleDePermissao.HEADER) Long usuarioId) {
        Usuario usuario = controleDePermissao.exigirPerfil(usuarioId, Perfil.JOGADOR);
        Jogador jogador = jogadorDAO.buscarPorUsuario(usuario.getId());
        return montarPainel(jogador);
    }

    /**
     * obterPainel(usuarioId, idJogador): RN-3. Se o jogador logado pedir o painel de outro,
     * registra "ACESSO_NEGADO_PAINEL" no log de segurança e responde 403. O log precisa ser
     * gravado mesmo com a exceção, por isso noRollbackFor.
     */
    @GetMapping("/{idJogador}/painel")
    @Transactional(noRollbackFor = PermissaoNegadaException.class)
    public PainelJogadorDTO obterPainel(@PathVariable Long idJogador,
                                        @RequestHeader(ControleDePermissao.HEADER) Long usuarioId) {
        Usuario usuario = controleDePermissao.exigirPerfil(usuarioId, Perfil.JOGADOR);
        Jogador jogadorLogado = jogadorDAO.buscarPorUsuario(usuario.getId());

        if (!jogadorLogado.getId().equals(idJogador)) {
            logSistemaDAO.registrar(TipoLog.SEGURANCA, usuario, "ACESSO_NEGADO_PAINEL",
                    "Tentativa de acessar o painel do jogador #" + idJogador
                            + " (usuário logado é o jogador #" + jogadorLogado.getId() + ").");
            throw new PermissaoNegadaException("Você só pode visualizar o seu próprio painel de desempenho.");
        }

        return montarPainel(jogadorLogado);
    }

    /** Busca as estatísticas (só eventos ENCERRADOS) e delega a montagem dos gráficos ao DTO. */
    private PainelJogadorDTO montarPainel(Jogador jogador) {
        List<Estatistica> individuais = estatisticaDAO.buscarEstatisticasIndividuais(jogador.getId());
        List<Estatistica> equipe = estatisticaDAO.buscarEstatisticasDaEquipe(jogador.getInstituicao().getId());
        return PainelJogadorDTO.de(jogador, individuais, equipe);
    }
}
