package br.ufscar.voleianalytics.controller.dto;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import br.ufscar.voleianalytics.model.Estatistica;
import br.ufscar.voleianalytics.model.EventoEsportivo;
import br.ufscar.voleianalytics.model.Fundamento;

/**
 * Resposta da TR.09: totais da equipe por fundamento e classificação, somados só
 * com as estatísticas que atenderam aos filtros (RN-2). Os seis fundamentos sempre vêm,
 * mesmo zerados, para a tela manter a estrutura (RN-3).
 *
 * @param totalEventos quantidade de eventos com dados dentro do filtro
 * @param eventos      esses eventos, do mais recente para o mais antigo
 * @param graficos     um gráfico por fundamento
 * @param semDados     true quando nenhum dado atende aos filtros (RN-3)
 */
public record DashboardDTO(int totalEventos, List<EventoResumoDTO> eventos,
                           List<GraficoFundamentoDTO> graficos, boolean semDados) {

    public static DashboardDTO de(List<Estatistica> estatisticas) {
        List<Estatistica> comDados = estatisticas.stream().filter(e -> e.getQuantidade() > 0).toList();

        Map<Long, EventoEsportivo> eventos = new LinkedHashMap<>();
        for (Estatistica e : comDados) {
            eventos.putIfAbsent(e.getEvento().getId(), e.getEvento());
        }
        List<EventoResumoDTO> eventosDTO = eventos.values().stream()
                .sorted(Comparator.comparing(EventoEsportivo::getDataHora).reversed())
                .map(EventoResumoDTO::de)
                .toList();

        List<GraficoFundamentoDTO> graficos = new ArrayList<>();
        for (Fundamento fundamento : Fundamento.values()) {
            List<FatiaDTO> fatias = new ArrayList<>();
            int total = 0;
            for (String classificacao : fundamento.getClassificacoes()) {
                int soma = comDados.stream()
                        .filter(e -> e.getFundamento() == fundamento && e.getClassificacao().equals(classificacao))
                        .mapToInt(Estatistica::getQuantidade)
                        .sum();
                fatias.add(new FatiaDTO(classificacao, soma));
                total += soma;
            }
            graficos.add(new GraficoFundamentoDTO(fundamento, total, fatias));
        }

        return new DashboardDTO(eventosDTO.size(), eventosDTO, graficos, comDados.isEmpty());
    }
}
