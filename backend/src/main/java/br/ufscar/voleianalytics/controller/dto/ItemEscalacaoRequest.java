package br.ufscar.voleianalytics.controller.dto;

import br.ufscar.voleianalytics.model.PosicaoQuadra;
import jakarta.validation.constraints.NotNull;

public record ItemEscalacaoRequest(@NotNull PosicaoQuadra posicaoQuadra, @NotNull Long jogadorId) {
}
