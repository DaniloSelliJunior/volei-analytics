package br.ufscar.voleianalytics.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Regras da TR.01 no modelo (sem Spring). */
class JogadorTest {

    private final Instituicao inst = new Instituicao("Teste", null, null, null, false);
    private final LocalDate nascimento = LocalDate.of(2004, 5, 10);

    private Jogador jogador() {
        return new Jogador("  Maria  ", " ", Posicao.PONTEIRO, List.of(Posicao.OPOSTO, Posicao.PONTEIRO),
                9, "M", nascimento, "", inst, null);
    }

    @Test
    void cadastroComTodosOsObrigatoriosPassa() {
        assertDoesNotThrow(() -> Jogador.validarDadosObrigatorios("Maria", Posicao.PONTEIRO, 9,
                "maria@volei.local", "123456", "M", nascimento));
    }

    @Test
    void cadastroSemObrigatoriosListaOsCamposQueFaltam() {
        RegraNegocioException e = assertThrows(RegraNegocioException.class,
                () -> Jogador.validarDadosObrigatorios(" ", null, null, "", null, "", null));
        assertEquals("Preencha os campos obrigatórios: Nome, Posição principal, Número da Camisa, E-mail, "
                + "Senha, Tamanho da Camisa, Data de Nascimento.", e.getMessage());
    }

    @Test
    void apelidoEDescricaoSaoOpcionais() {
        Jogador j = jogador();
        assertEquals("Maria", j.getNome());
        assertNull(j.getApelido());
        assertNull(j.getDescricao());
        assertTrue(j.isAtivo());
    }

    @Test
    void posicaoPrincipalNaoSeRepeteNasSecundarias() {
        assertEquals(List.of(Posicao.OPOSTO), jogador().getPosicoesSecundarias());
    }

    @Test
    void jogadorComEstatisticasNaoPodeSerExcluido() {
        RegraNegocioException e = assertThrows(RegraNegocioException.class,
                () -> jogador().validarExclusao(true, false));
        assertTrue(e.getMessage().contains("desativar"));
    }

    @Test
    void jogadorEscaladoNaoPodeSerExcluido() {
        assertThrows(RegraNegocioException.class, () -> jogador().validarExclusao(false, true));
    }

    @Test
    void jogadorSemVinculosPodeSerExcluido() {
        assertDoesNotThrow(() -> jogador().validarExclusao(false, false));
    }

    @Test
    void desativarDeixaOJogadorInativo() {
        Jogador j = jogador();
        j.desativar();
        assertFalse(j.isAtivo());
    }

    @Test
    void naoDesativaDuasVezes() {
        Jogador j = jogador();
        j.desativar();
        assertThrows(RegraNegocioException.class, j::desativar);
    }

    @Test
    void jogadorSemIdDeInstituicaoNaoPertenceANenhuma() {
        assertFalse(jogador().pertenceA(inst)); // instituição ainda não salva não tem id
        assertFalse(jogador().pertenceA(null));
    }
}
