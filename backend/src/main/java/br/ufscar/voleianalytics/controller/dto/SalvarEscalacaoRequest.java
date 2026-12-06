package br.ufscar.voleianalytics.controller.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record SalvarEscalacaoRequest(@NotNull @Valid List<ItemEscalacaoRequest> itens) {
}
