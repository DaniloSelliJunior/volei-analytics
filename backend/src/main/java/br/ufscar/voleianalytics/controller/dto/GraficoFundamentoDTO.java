package br.ufscar.voleianalytics.controller.dto;

import java.util.List;

import br.ufscar.voleianalytics.model.Fundamento;

/** TR.09: dados de um gráfico de pizza de um fundamento (fatias na ordem de Fundamento.getClassificacoes()). */
public record GraficoFundamentoDTO(Fundamento fundamento, int total, List<FatiaDTO> fatias) {
}
