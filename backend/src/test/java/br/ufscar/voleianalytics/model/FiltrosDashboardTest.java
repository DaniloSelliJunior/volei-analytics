package br.ufscar.voleianalytics.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

/** Regras da TR.09 no modelo (sem Spring). */
class FiltrosDashboardTest {

    private final Instituicao inst = new Instituicao("Teste", null, null, null, false);

    private EventoEsportivo partida(LocalDateTime dataHora, String adversario) {
        return new EventoEsportivo(TipoEvento.PARTIDA, dataHora, "Ginásio", adversario,
                FormatoDisputa.MELHOR_DE_3, inst, null);
    }

    private EventoEsportivo treino(LocalDateTime dataHora) {
        return new EventoEsportivo(TipoEvento.TREINO, dataHora, "Quadra", null, null, inst, null);
    }

    private final EventoEsportivo leoes = partida(LocalDateTime.of(2026, 10, 18, 15, 0), "Leões FC");
    private final EventoEsportivo tigres = partida(LocalDateTime.of(2026, 11, 8, 10, 0), "Tigres Vôlei");
    private final EventoEsportivo treino = treino(LocalDateTime.of(2026, 11, 29, 9, 0));

    // ---------- RN-1: validação do período ----------

    @Test
    void dataFimAnteriorADataInicioEhInvalida() {
        FiltrosDashboard f = new FiltrosDashboard(LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 1), null, null);
        RegraNegocioException e = assertThrows(RegraNegocioException.class, f::validarPeriodo);
        assertTrue(e.getMessage().contains("Data Fim"));
    }

    @Test
    void datasIguaisSaoValidas() {
        LocalDate dia = LocalDate.of(2026, 10, 18);
        assertDoesNotThrow(new FiltrosDashboard(dia, dia, null, null)::validarPeriodo);
    }

    @Test
    void periodoSemUmaDasDatasEhValido() {
        assertDoesNotThrow(new FiltrosDashboard(null, null, null, null)::validarPeriodo);
        assertDoesNotThrow(new FiltrosDashboard(LocalDate.of(2026, 11, 1), null, null, null)::validarPeriodo);
        assertDoesNotThrow(new FiltrosDashboard(null, LocalDate.of(2026, 11, 1), null, null)::validarPeriodo);
    }

    // ---------- RN-1: o evento atende aos filtros? ----------

    @Test
    void semFiltrosAceitaTudo() {
        FiltrosDashboard f = new FiltrosDashboard(null, null, null, null);
        assertTrue(f.aceita(leoes));
        assertTrue(f.aceita(tigres));
        assertTrue(f.aceita(treino));
    }

    @Test
    void periodoEhInclusivoNosDoisLimites() {
        // A partida é às 15h do dia 18: Data Fim = 18 deve incluí-la.
        LocalDate dia = LocalDate.of(2026, 10, 18);
        FiltrosDashboard f = new FiltrosDashboard(dia, dia, null, null);
        assertTrue(f.aceita(leoes));
        assertFalse(f.aceita(tigres));
    }

    @Test
    void periodoExcluiEventosForaDoIntervalo() {
        FiltrosDashboard f = new FiltrosDashboard(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null, null);
        assertFalse(f.aceita(leoes));
        assertTrue(f.aceita(tigres));
        assertTrue(f.aceita(treino));
    }

    @Test
    void adversarioContemIgnorandoMaiusculas() {
        assertTrue(new FiltrosDashboard(null, null, "leões", null).aceita(leoes));
        assertTrue(new FiltrosDashboard(null, null, "LEÕES FC", null).aceita(leoes));
        assertTrue(new FiltrosDashboard(null, null, "  vôlei ", null).aceita(tigres));
        assertFalse(new FiltrosDashboard(null, null, "leões", null).aceita(tigres));
    }

    @Test
    void filtroDeAdversarioExcluiTreinos() {
        assertFalse(new FiltrosDashboard(null, null, "leões", null).aceita(treino));
    }

    @Test
    void adversarioEmBrancoEhIgnorado() {
        FiltrosDashboard f = new FiltrosDashboard(null, null, "   ", null);
        assertNull(f.getNomeAdversario());
        assertTrue(f.aceita(treino));
    }

    @Test
    void filtraPorTipoDeEvento() {
        FiltrosDashboard soTreinos = new FiltrosDashboard(null, null, null, TipoEvento.TREINO);
        assertTrue(soTreinos.aceita(treino));
        assertFalse(soTreinos.aceita(leoes));

        FiltrosDashboard soPartidas = new FiltrosDashboard(null, null, null, TipoEvento.PARTIDA);
        assertTrue(soPartidas.aceita(leoes));
        assertFalse(soPartidas.aceita(treino));
    }

    @Test
    void combinacaoExigeTodosOsFiltros() {
        FiltrosDashboard f = new FiltrosDashboard(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30),
                "tigres", TipoEvento.PARTIDA);
        assertTrue(f.aceita(tigres));
        assertFalse(f.aceita(leoes));   // fora do período e outro adversário
        assertFalse(f.aceita(treino));  // tipo diferente e sem adversário

        FiltrosDashboard semResultado = new FiltrosDashboard(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30),
                "leões", TipoEvento.PARTIDA);
        assertFalse(semResultado.aceita(leoes));
        assertFalse(semResultado.aceita(tigres));
    }
}
