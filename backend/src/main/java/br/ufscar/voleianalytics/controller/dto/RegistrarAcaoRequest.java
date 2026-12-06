package br.ufscar.voleianalytics.controller.dto;

import br.ufscar.voleianalytics.model.Fundamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistrarAcaoRequest(
        @NotNull Long idJogador,
        @NotNull Fundamento fundamento,
        @NotBlank String classificacao,
        int delta
) {
}