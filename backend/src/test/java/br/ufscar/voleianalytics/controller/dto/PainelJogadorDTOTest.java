package br.ufscar.voleianalytics.controller.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.ufscar.voleianalytics.model.Estatistica;
import br.ufscar.voleianalytics.model.EventoEsportivo;
import br.ufscar.voleianalytics.model.Fundamento;
import br.ufscar.voleianalytics.model.Instituicao;
import br.ufscar.voleianalytics.model.Jogador;
import br.ufscar.voleianalytics.model.Perfil;
import br.ufscar.voleianalytics.model.Posicao;
import br.ufscar.voleianalytics.model.TipoEvento;
import br.ufscar.voleianalytics.model.Usuario;

/** J.01: agregação dos gráficos e restrição aos fundamentos da posição (RN-1). */
class PainelJogadorDTOTest {

    private Instituicao instituicao;
    private EventoEsportivo eventoEncerrado;
    private Jogador libero;
    private Jogador ponteiro;

    @BeforeEach
    void preparar() {
        instituicao = new Instituicao("Vôlei UFSCar", "volei@ufscar.br", "16999990000", "São Carlos", true);
        Usuario treinador = new Usuario("Carlos", "treinador@volei.local", "123456", Perfil.TREINADOR, instituicao);
        eventoEncerrado = new EventoEsportivo(TipoEvento.TREINO, LocalDateTime.of(2026, 11, 29, 9, 0),
                "Quadra 2 - UFSCar", null, null, instituicao, treinador);
        eventoEncerrado.encerrar();

        libero = new Jogador("Player G", null, Posicao.LIBERO, 7, instituicao, null);
        ponteiro = new Jogador("Player C", null, Posicao.PONTEIRO, 3, instituicao, null);
    }

    @Test
    void individuaisMostramApenasOsFundamentosDaPosicao() {
        List<Estatistica> doLibero = List.of(
                new Estatistica(libero, eventoEncerrado, null, Fundamento.DEFESA, "Def", 3),
                new Estatistica(libero, eventoEncerrado, null, Fundamento.PASSE, "A", 2));

        PainelJogadorDTO painel = PainelJogadorDTO.de(libero, doLibero, List.of());

        // Líbero só tem Defesa e Passe permitidos (Posicao.fundamentosPermitidos).
        assertEquals(List.of(Fundamento.DEFESA, Fundamento.PASSE), fundamentos(painel.individuais()));
        assertEquals(3, grafico(painel.individuais(), Fundamento.DEFESA).total());
        assertEquals(2, grafico(painel.individuais(), Fundamento.PASSE).total());
        assertTrue(painel.temDadosIndividuais());
    }

    @Test
    void equipeSomaTodosOsFundamentosDeTodosOsJogadores() {
        List<Estatistica> daEquipe = List.of(
                new Estatistica(ponteiro, eventoEncerrado, null, Fundamento.ATAQUE, "Dentro", 4),
                new Estatistica(libero, eventoEncerrado, null, Fundamento.DEFESA, "Def", 6),
                new Estatistica(ponteiro, eventoEncerrado, null, Fundamento.ATAQUE, "Fora", 2));

        PainelJogadorDTO painel = PainelJogadorDTO.de(libero, List.of(), daEquipe);

        // A equipe sempre tem os seis fundamentos, mesmo os sem registro.
        assertEquals(Fundamento.values().length, painel.equipe().size());
        assertEquals(6, grafico(painel.equipe(), Fundamento.ATAQUE).total());
        assertEquals(6, grafico(painel.equipe(), Fundamento.DEFESA).total());
        assertTrue(painel.temDadosEquipe());
        assertFalse(painel.temDadosIndividuais());
    }

    @Test
    void semEstatisticasMarcatemDadosComoFalso() {
        PainelJogadorDTO painel = PainelJogadorDTO.de(libero, List.of(), List.of());

        assertFalse(painel.temDadosIndividuais());
        assertFalse(painel.temDadosEquipe());
        assertTrue(painel.individuais().stream().allMatch(g -> g.total() == 0));
    }

    private static List<Fundamento> fundamentos(List<GraficoFundamentoDTO> graficos) {
        return graficos.stream().map(GraficoFundamentoDTO::fundamento).toList();
    }

    private static GraficoFundamentoDTO grafico(List<GraficoFundamentoDTO> graficos, Fundamento fundamento) {
        return graficos.stream().filter(g -> g.fundamento() == fundamento).findFirst().orElseThrow();
    }
}
