package br.ufscar.voleianalytics.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.ufscar.voleianalytics.controller.dto.CadastroJogadorRequest;
import br.ufscar.voleianalytics.controller.dto.ElencoDTO;
import br.ufscar.voleianalytics.controller.dto.JogadorDTO;
import br.ufscar.voleianalytics.dao.EstatisticaDAO;
import br.ufscar.voleianalytics.dao.JogadorDAO;
import br.ufscar.voleianalytics.dao.UsuarioDAO;
import br.ufscar.voleianalytics.model.Instituicao;
import br.ufscar.voleianalytics.model.Jogador;
import br.ufscar.voleianalytics.model.Perfil;
import br.ufscar.voleianalytics.model.PermissaoNegadaException;
import br.ufscar.voleianalytics.model.RegraNegocioException;
import br.ufscar.voleianalytics.model.Usuario;
import jakarta.validation.Valid;

/**
 * TR.01 - Gerenciar o cadastro dos jogadores da Instituição (dono: Enzo).
 * Segue os diagramas de classe e de sequência de projeto em docs/diagramas/tr01/.
 */
@RestController
@RequestMapping("/api/jogadores")
public class JogadorController {

    private final JogadorDAO jogadorDAO;
    private final UsuarioDAO usuarioDAO;
    private final EstatisticaDAO estatisticaDAO;
    private final ControleDePermissao controleDePermissao;

    public JogadorController(JogadorDAO jogadorDAO, UsuarioDAO usuarioDAO, EstatisticaDAO estatisticaDAO,
                             ControleDePermissao controleDePermissao) {
        this.jogadorDAO = jogadorDAO;
        this.usuarioDAO = usuarioDAO;
        this.estatisticaDAO = estatisticaDAO;
        this.controleDePermissao = controleDePermissao;
    }

    /** listarJogadores(usuarioId): elenco da Instituição do Treinador, ativos e desativados. */
    @GetMapping
    @Transactional(readOnly = true)
    public ElencoDTO listarJogadores(@RequestHeader(ControleDePermissao.HEADER) Long usuarioId) {
        Usuario treinador = controleDePermissao.exigirPerfil(usuarioId, Perfil.TREINADOR);
        Instituicao instituicao = exigirInstituicao(treinador);
        List<Jogador> jogadores = jogadorDAO.listarPorInstituicao(instituicao.getId());
        return ElencoDTO.de(instituicao, jogadores);
    }

    /** cadastrarJogador(usuarioId, dados): RN-1, RN-2 e criação do jogador com a sua conta de login. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public JogadorDTO cadastrarJogador(@RequestHeader(ControleDePermissao.HEADER) Long usuarioId,
                                       @Valid @RequestBody CadastroJogadorRequest dados) {
        Usuario treinador = controleDePermissao.exigirPerfil(usuarioId, Perfil.TREINADOR);
        Instituicao instituicao = exigirInstituicao(treinador);
        Jogador.validarDadosObrigatorios(dados.nome(), dados.posicao(), dados.numeroCamisa(), dados.email(),
                dados.senha(), dados.tamanhoCamisa(), dados.dataNascimento());

        boolean emailDuplicado = usuarioDAO.existeEmail(dados.email());
        if (emailDuplicado) {
            throw new RegraNegocioException("O e-mail " + dados.email().trim() + " já está cadastrado na plataforma.");
        }
        boolean camisaEmUso = jogadorDAO.existeNumeroCamisaAtivo(instituicao.getId(), dados.numeroCamisa());
        if (camisaEmUso) {
            throw new RegraNegocioException("O número de camisa " + dados.numeroCamisa()
                    + " já pertence a outro jogador ativo da equipe.");
        }

        Usuario conta = usuarioDAO.inserir(new Usuario(dados.nome().trim(), dados.email().trim(), dados.senha(),
                Perfil.JOGADOR, instituicao));
        Jogador novoJogador = new Jogador(dados.nome(), dados.apelido(), dados.posicao(),
                dados.posicoesSecundarias(), dados.numeroCamisa(), dados.tamanhoCamisa(), dados.dataNascimento(),
                dados.descricao(), instituicao, conta);
        jogadorDAO.salvar(novoJogador);
        return JogadorDTO.de(novoJogador);
    }

    /** excluirJogador(usuarioId, idJogador): RN-3, só exclui quem não tem estatísticas. */
    @DeleteMapping("/{idJogador}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void excluirJogador(@RequestHeader(ControleDePermissao.HEADER) Long usuarioId,
                               @PathVariable Long idJogador) {
        Usuario treinador = controleDePermissao.exigirPerfil(usuarioId, Perfil.TREINADOR);
        Instituicao instituicao = exigirInstituicao(treinador);
        Jogador jogador = jogadorDAO.buscarPorId(idJogador);
        exigirMesmaInstituicao(jogador, instituicao);

        boolean possuiEstatisticas = estatisticaDAO.possuiEstatisticasVinculadas(idJogador);
        boolean estaEscalado = jogadorDAO.estaEmAlgumaEscalacao(idJogador);
        jogador.validarExclusao(possuiEstatisticas, estaEscalado);

        Usuario conta = jogador.getUsuario();
        jogadorDAO.excluir(jogador);
        if (conta != null) {
            usuarioDAO.excluir(conta); // libera o e-mail do jogador excluído
        }
    }

    /** desativarJogador(usuarioId, idJogador): RN-3, o atleta sai do elenco ativo e libera a camisa. */
    @PatchMapping("/{idJogador}/desativar")
    @Transactional
    public JogadorDTO desativarJogador(@RequestHeader(ControleDePermissao.HEADER) Long usuarioId,
                                       @PathVariable Long idJogador) {
        Usuario treinador = controleDePermissao.exigirPerfil(usuarioId, Perfil.TREINADOR);
        Instituicao instituicao = exigirInstituicao(treinador);
        Jogador jogador = jogadorDAO.buscarPorId(idJogador);
        exigirMesmaInstituicao(jogador, instituicao);

        jogador.desativar();
        jogadorDAO.salvar(jogador);
        return JogadorDTO.de(jogador);
    }

    /** PC-1: o Treinador precisa estar vinculado a uma Instituição. */
    private Instituicao exigirInstituicao(Usuario treinador) {
        if (treinador.getInstituicao() == null) {
            throw new PermissaoNegadaException("O Treinador precisa estar vinculado a uma Instituição.");
        }
        return treinador.getInstituicao();
    }

    private void exigirMesmaInstituicao(Jogador jogador, Instituicao instituicao) {
        if (!jogador.pertenceA(instituicao)) {
            throw new PermissaoNegadaException("Este jogador não pertence à sua Instituição.");
        }
    }
}
