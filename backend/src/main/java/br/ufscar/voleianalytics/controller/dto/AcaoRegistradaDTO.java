package br.ufscar.voleianalytics.controller.dto;

import br.ufscar.voleianalytics.model.Estatistica;
import br.ufscar.voleianalytics.model.Fundamento;

public record AcaoRegistradaDTO(
        Long idJogador,
        Fundamento fundamento,
        String classificacao,
        int novoValor
) {
    public static AcaoRegistradaDTO de(Estatistica estat) {
        return new AcaoRegistradaDTO(
                estat.getJogador().getId(),
                estat.getFundamento(),
                estat.getClassificacao(),
                estat.getQuantidade()
        );
    }
}