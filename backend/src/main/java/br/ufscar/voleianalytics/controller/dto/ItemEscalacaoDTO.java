package br.ufscar.voleianalytics.controller.dto;

import br.ufscar.voleianalytics.model.ItemEscalacao;
import br.ufscar.voleianalytics.model.Posicao;
import br.ufscar.voleianalytics.model.PosicaoQuadra;

public record ItemEscalacaoDTO(PosicaoQuadra posicaoQuadra, String rotuloPosicao,
                               Long jogadorId, String jogadorNome, int numeroCamisa, Posicao posicaoJogador) {

    public static ItemEscalacaoDTO de(ItemEscalacao item) {
        var j = item.getJogador();
        return new ItemEscalacaoDTO(
                item.getPosicaoQuadra(),
                item.getPosicaoQuadra().getRotulo(),
                j.getId(),
                j.getNome(),
                j.getNumeroCamisa(),
                j.getPosicao()
        );
    }
}
