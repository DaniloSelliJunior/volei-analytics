package br.ufscar.voleianalytics.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

/** Regras da TR.10 no modelo (sem Spring). */
class EventoEsportivoTest {

    private EventoEsportivo partida(FormatoDisputa formato) {
        Instituicao inst = new Instituicao("Teste", null, null, null, false);
        return new EventoEsportivo(TipoEvento.PARTIDA, LocalDateTime.now(), "Ginásio", "Rival", formato, inst, null);
    }

    @Test
    void primeiroSetComecaEmAndamento() {
        EventoEsportivo e = partida(FormatoDisputa.MELHOR_DE_3);
        SetPartida s = e.criarProximoSet();
        assertEquals(1, s.getNumero());
        assertEquals(StatusSet.EM_ANDAMENTO, s.getStatus());
        assertEquals(s, e.obterSetEmAndamento());
    }

    @Test
    void naoIniciaSetComOutroEmAndamento() {
        EventoEsportivo e = partida(FormatoDisputa.MELHOR_DE_3);
        e.criarProximoSet();
        assertThrows(RegraNegocioException.class, e::criarProximoSet);
    }

    @Test
    void melhorDe3TerminaQuandoUmLadoVence2Sets() {
        EventoEsportivo e = partida(FormatoDisputa.MELHOR_DE_3);
        e.criarProximoSet().encerrar(25, 20);
        assertFalse(e.formatoConcluido());
        e.criarProximoSet().encerrar(25, 22);
        assertTrue(e.formatoConcluido());
        assertNull(e.obterSetEmAndamento());
        assertThrows(RegraNegocioException.class, e::criarProximoSet);
    }

    @Test
    void melhorDe3PodeIrAoTerceiroSet() {
        EventoEsportivo e = partida(FormatoDisputa.MELHOR_DE_3);
        e.criarProximoSet().encerrar(25, 20);
        e.criarProximoSet().encerrar(18, 25);
        assertFalse(e.formatoConcluido());
        SetPartida terceiro = e.criarProximoSet();
        assertEquals(3, terceiro.getNumero());
        terceiro.encerrar(15, 13);
        assertTrue(e.formatoConcluido());
        assertEquals(2, e.contarSetsVencidos(LadoVencedor.EQUIPE));
        assertEquals(1, e.contarSetsVencidos(LadoVencedor.ADVERSARIO));
    }

    @Test
    void setUnicoTerminaNoPrimeiroSet() {
        EventoEsportivo e = partida(FormatoDisputa.SET_UNICO);
        e.criarProximoSet().encerrar(20, 25);
        assertTrue(e.formatoConcluido());
    }

    @Test
    void treinoNaoTemSets() {
        Instituicao inst = new Instituicao("Teste", null, null, null, false);
        EventoEsportivo treino = new EventoEsportivo(TipoEvento.TREINO, LocalDateTime.now(), "Quadra", null, null, inst, null);
        assertThrows(RegraNegocioException.class, treino::criarProximoSet);
    }

    @Test
    void partidaCanceladaNaoIniciaSet() {
        EventoEsportivo e = partida(FormatoDisputa.MELHOR_DE_5);
        e.cancelar();
        assertThrows(RegraNegocioException.class, e::criarProximoSet);
    }

    @Test
    void encerraOSetEmAndamentoComOPlacar() {
        EventoEsportivo e = partida(FormatoDisputa.MELHOR_DE_3);
        SetPartida s = e.criarProximoSet();
        SetPartida encerrado = e.encerrarSetEmAndamento(25, 21);
        assertEquals(s, encerrado);
        assertEquals(StatusSet.ENCERRADO, s.getStatus());
        assertNull(e.obterSetEmAndamento());
    }

    @Test
    void naoEncerraSemSetEmAndamento() {
        EventoEsportivo e = partida(FormatoDisputa.MELHOR_DE_3);
        assertThrows(RegraNegocioException.class, () -> e.encerrarSetEmAndamento(25, 21));
    }

    @Test
    void naoEncerraSetDePartidaCancelada() {
        EventoEsportivo e = partida(FormatoDisputa.MELHOR_DE_3);
        e.criarProximoSet();
        e.cancelar();
        assertThrows(RegraNegocioException.class, () -> e.encerrarSetEmAndamento(25, 21));
    }
}
