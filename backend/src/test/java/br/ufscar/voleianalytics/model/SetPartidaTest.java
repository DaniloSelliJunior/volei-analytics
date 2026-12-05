package br.ufscar.voleianalytics.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class SetPartidaTest {

    private SetPartida novoSet() {
        Instituicao inst = new Instituicao("Teste", null, null, null, false);
        EventoEsportivo e = new EventoEsportivo(TipoEvento.PARTIDA, LocalDateTime.now(), "Ginásio", "Rival",
                FormatoDisputa.MELHOR_DE_5, inst, null);
        return e.criarProximoSet();
    }

    @Test
    void encerrarRegistraPlacarEVencedor() {
        SetPartida s = novoSet();
        assertNull(s.getVencedor());
        s.encerrar(23, 25);
        assertEquals(StatusSet.ENCERRADO, s.getStatus());
        assertEquals(LadoVencedor.ADVERSARIO, s.getVencedor());
    }

    @Test
    void naoAceitaEmpateNemPlacarNegativo() {
        SetPartida s = novoSet();
        assertThrows(RegraNegocioException.class, () -> s.encerrar(25, 25));
        assertThrows(RegraNegocioException.class, () -> s.encerrar(-1, 25));
    }

    @Test
    void naoEncerraDuasVezes() {
        SetPartida s = novoSet();
        s.encerrar(25, 10);
        assertThrows(RegraNegocioException.class, () -> s.encerrar(25, 12));
    }
}
