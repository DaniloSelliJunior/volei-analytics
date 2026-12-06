package br.ufscar.voleianalytics.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EstatisticaTest {

    private Instituicao instituicao;
    private Usuario treinador;
    private EventoEsportivo partidaAberta;
    private SetPartida setEmAndamento;
    private Jogador libero;
    private Jogador levantador;
    private Jogador ponteiro;

    @BeforeEach
    void preparar() {
        instituicao = new Instituicao("Vôlei UFSCar", "volei@ufscar.br", "16999990000", "São Carlos", true);
        treinador = new Usuario("Carlos", "treinador@volei.local", "123456", Perfil.TREINADOR, instituicao);
        partidaAberta = new EventoEsportivo(
                TipoEvento.PARTIDA,
                LocalDateTime.of(2026, 12, 12, 15, 0),
                "Ginásio UFSCar",
                "Falcões EC",
                FormatoDisputa.MELHOR_DE_5,
                instituicao,
                treinador
        );
        setEmAndamento = partidaAberta.criarProximoSet();
        libero = new Jogador("Player H", "H", Posicao.LIBERO, 8, instituicao, null);
        levantador = new Jogador("Player A", "A", Posicao.LEVANTADOR, 1, instituicao, null);
        ponteiro = new Jogador("Player C", "C", Posicao.PONTEIRO, 3, instituicao, null);
    }

    @Test
    void deveIncrementarEDecrementarComMinimoZero() {
        Estatistica estat = new Estatistica(ponteiro, partidaAberta, setEmAndamento, Fundamento.PASSE, "A", 0);

        estat.atualizarContador(1);
        estat.atualizarContador(1);
        assertEquals(2, estat.getQuantidade());

        estat.atualizarContador(-1);
        assertEquals(1, estat.getQuantidade());

        estat.atualizarContador(-5);
        assertEquals(0, estat.getQuantidade());
    }

    @Test
    void deveRejeitarClassificacaoInvalidaParaOFundamento() {
        assertThrows(RegraNegocioException.class, () ->
                new Estatistica(ponteiro, partidaAberta, setEmAndamento, Fundamento.PASSE, "ACE", 0));
    }

    @Test
    void deveRespeitarFundamentosPermitidosPorPosicao() {
        // Líbero não pode atacar
        assertThrows(RegraNegocioException.class, () ->
                new Estatistica(libero, partidaAberta, setEmAndamento, Fundamento.ATAQUE, "Dentro", 0));

        // Levantador não possui Defesa
        assertThrows(RegraNegocioException.class, () ->
                new Estatistica(levantador, partidaAberta, setEmAndamento, Fundamento.DEFESA, "Def", 0));

        // Ponteiro não possui Levantamento
        assertThrows(RegraNegocioException.class, () ->
                new Estatistica(ponteiro, partidaAberta, setEmAndamento, Fundamento.LEVANTAMENTO, "Pipe", 0));
    }

    @Test
    void deveBloquearAtualizacaoEmEventoCanceladoOuEncerrado() {
        Estatistica estat = new Estatistica(libero, partidaAberta, setEmAndamento, Fundamento.DEFESA, "Def", 1);
        partidaAberta.cancelar();

        RegraNegocioException ex = assertThrows(RegraNegocioException.class, () -> estat.atualizarContador(1));
        assertEquals("Evento disponível apenas para leitura.", ex.getMessage());
    }
}