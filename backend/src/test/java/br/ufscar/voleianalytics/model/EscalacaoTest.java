package br.ufscar.voleianalytics.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Regras da TR.07 no modelo (sem Spring). */
class EscalacaoTest {

    private Instituicao instituicao;
    private Usuario treinador;
    private EventoEsportivo partida;
    private List<Jogador> elenco;

    @BeforeEach
    void preparar() {
        instituicao = new Instituicao("Vôlei UFSCar", "volei@ufscar.br", "16999990000", "São Carlos", true);
        treinador = new Usuario("Carlos", "treinador@volei.local", "123456", Perfil.TREINADOR, instituicao);
        partida = new EventoEsportivo(
                TipoEvento.PARTIDA,
                LocalDateTime.of(2026, 12, 12, 15, 0),
                "Ginásio UFSCar",
                "Águias Vôlei",
                FormatoDisputa.MELHOR_DE_3,
                instituicao,
                treinador
        );
        elenco = List.of(
                new Jogador("PLAYER_A", null, Posicao.LEVANTADOR, 1, instituicao, null),
                new Jogador("PLAYER_B", null, Posicao.OPOSTO, 2, instituicao, null),
                new Jogador("PLAYER_C", null, Posicao.PONTEIRO, 3, instituicao, null),
                new Jogador("PLAYER_D", null, Posicao.PONTEIRO, 4, instituicao, null),
                new Jogador("PLAYER_E", null, Posicao.CENTRAL, 5, instituicao, null),
                new Jogador("PLAYER_F", null, Posicao.CENTRAL, 6, instituicao, null),
                new Jogador("PLAYER_G", null, Posicao.LIBERO, 7, instituicao, null)
        );
    }

    private void preencherSeisTitulares(Escalacao escalacao) {
        escalacao.adicionarItem(elenco.get(0), PosicaoQuadra.LEVANTADOR);
        escalacao.adicionarItem(elenco.get(1), PosicaoQuadra.OPOSTO);
        escalacao.adicionarItem(elenco.get(2), PosicaoQuadra.PONTA_1);
        escalacao.adicionarItem(elenco.get(3), PosicaoQuadra.PONTA_2);
        escalacao.adicionarItem(elenco.get(4), PosicaoQuadra.CENTRAL_1);
        escalacao.adicionarItem(elenco.get(5), PosicaoQuadra.CENTRAL_2);
    }

    @Test
    void aceitaSeisTitularesSemLibero() {
        Escalacao escalacao = new Escalacao(partida);
        preencherSeisTitulares(escalacao);

        assertTrue(escalacao.posicoesObrigatoriasPreenchidas());
        assertFalse(escalacao.possuiJogadorDuplicado());
        assertEquals(6, escalacao.getItens().size());
        assertDoesNotThrow(escalacao::validar);
    }

    @Test
    void aceitaSeisTitularesComLibero() {
        Escalacao escalacao = new Escalacao(partida);
        preencherSeisTitulares(escalacao);
        escalacao.adicionarItem(elenco.get(6), PosicaoQuadra.LIBERO);

        assertTrue(escalacao.posicoesObrigatoriasPreenchidas());
        assertFalse(escalacao.possuiJogadorDuplicado());
        assertEquals(7, escalacao.getItens().size());
        assertDoesNotThrow(escalacao::validar);
    }

    @Test
    void rejeitaQuandoFaltaPosicaoObrigatoria() {
        Escalacao escalacao = new Escalacao(partida);
        escalacao.adicionarItem(elenco.get(0), PosicaoQuadra.LEVANTADOR);
        escalacao.adicionarItem(elenco.get(1), PosicaoQuadra.OPOSTO);
        escalacao.adicionarItem(elenco.get(2), PosicaoQuadra.PONTA_1);
        escalacao.adicionarItem(elenco.get(3), PosicaoQuadra.PONTA_2);
        escalacao.adicionarItem(elenco.get(4), PosicaoQuadra.CENTRAL_1);
        escalacao.adicionarItem(elenco.get(6), PosicaoQuadra.LIBERO);

        assertFalse(escalacao.posicoesObrigatoriasPreenchidas());
        assertThrows(RegraNegocioException.class, escalacao::validar);
    }

    @Test
    void rejeitaJogadorRepetidoEntrePosicoesDeLinha() {
        Escalacao escalacao = new Escalacao(partida);
        escalacao.adicionarItem(elenco.get(0), PosicaoQuadra.LEVANTADOR);
        escalacao.adicionarItem(elenco.get(1), PosicaoQuadra.OPOSTO);
        escalacao.adicionarItem(elenco.get(2), PosicaoQuadra.PONTA_1);
        escalacao.adicionarItem(elenco.get(3), PosicaoQuadra.PONTA_2);
        escalacao.adicionarItem(elenco.get(4), PosicaoQuadra.CENTRAL_1);
        escalacao.adicionarItem(elenco.get(4), PosicaoQuadra.CENTRAL_2);

        assertTrue(escalacao.posicoesObrigatoriasPreenchidas());
        assertTrue(escalacao.possuiJogadorDuplicado());
        assertThrows(RegraNegocioException.class, escalacao::validar);
    }

    @Test
    void rejeitaMesmoJogadorComoTitularELibero() {
        Escalacao escalacao = new Escalacao(partida);
        preencherSeisTitulares(escalacao);
        escalacao.adicionarItem(elenco.get(1), PosicaoQuadra.LIBERO);

        assertTrue(escalacao.possuiJogadorDuplicado());
        assertThrows(RegraNegocioException.class, escalacao::validar);
    }

    @Test
    void rejeitaPosicaoDuplicadaNaEscalacao() {
        Escalacao escalacao = new Escalacao(partida);
        escalacao.adicionarItem(elenco.get(0), PosicaoQuadra.LEVANTADOR);

        assertThrows(RegraNegocioException.class,
                () -> escalacao.adicionarItem(elenco.get(1), PosicaoQuadra.LEVANTADOR));
    }

    @Test
    void rejeitaJogadorInativoOuDeOutraInstituicao() {
        Escalacao escalacao = new Escalacao(partida);
        Jogador inativo = new Jogador("INATIVO", null, Posicao.PONTEIRO, 9, instituicao, null);
        inativo.setAtivo(false);

        assertThrows(RegraNegocioException.class,
                () -> escalacao.adicionarItem(inativo, PosicaoQuadra.PONTA_1));

        Instituicao outra = new Instituicao("Outra Equipe", null, null, null, false);
        Jogador deFora = new Jogador("FORA", null, Posicao.OPOSTO, 10, outra, null);

        assertThrows(PermissaoNegadaException.class,
                () -> escalacao.adicionarItem(deFora, PosicaoQuadra.OPOSTO));
    }

    @Test
    void rejeitaTreinoOuPartidaNaoAberta() {
        EventoEsportivo treino = new EventoEsportivo(
                TipoEvento.TREINO, LocalDateTime.now(), "Quadra 2", null, null, instituicao, treinador);
        assertThrows(RegraNegocioException.class, () -> new Escalacao(treino));

        Escalacao escalacao = new Escalacao(partida);
        preencherSeisTitulares(escalacao);
        partida.cancelar();
        assertThrows(RegraNegocioException.class, escalacao::validar);
    }
}
