package br.ufscar.voleianalytics.controller.dto;

import br.ufscar.voleianalytics.model.PosicaoQuadra;

public record PosicaoQuadraDTO(PosicaoQuadra codigo, String rotulo, boolean obrigatoria) {

    public static PosicaoQuadraDTO de(PosicaoQuadra p) {
        return new PosicaoQuadraDTO(p, p.getRotulo(), p.isObrigatoria());
    }
}
