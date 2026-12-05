package br.ufscar.voleianalytics.controller.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record EncerrarSetRequest(@NotNull @Min(0) Integer pontosEquipe,
                                 @NotNull @Min(0) Integer pontosAdversario) {
}
