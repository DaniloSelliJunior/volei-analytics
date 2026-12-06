package br.ufscar.voleianalytics.controller.dto;

/** TR.09: uma fatia do gráfico de pizza (uma classificação do fundamento e o total somado). */
public record FatiaDTO(String classificacao, int quantidade) {
}
