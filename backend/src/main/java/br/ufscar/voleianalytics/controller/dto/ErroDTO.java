package br.ufscar.voleianalytics.controller.dto;

/** Formato único de erro da API: {"erro": "mensagem"}. */
public record ErroDTO(String erro) {
}
