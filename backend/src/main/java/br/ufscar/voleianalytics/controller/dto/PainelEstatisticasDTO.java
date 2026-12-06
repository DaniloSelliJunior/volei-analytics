package br.ufscar.voleianalytics.controller.dto;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import br.ufscar.voleianalytics.model.Estatistica;
import br.ufscar.voleianalytics.model.EventoEsportivo;
import br.ufscar.voleianalytics.model.Fundamento;
import br.ufscar.voleianalytics.model.Jogador;
import br.ufscar.voleianalytics.model.SetPartida;
import br.ufscar.voleianalytics.model.StatusEvento;
import br.ufscar.voleianalytics.model.TipoEvento;

public record PainelEstatisticasDTO(
        Long idEvento,
        TipoEvento tipo,
        LocalDateTime dataHora,
        String local,
        String adversario,
        StatusEvento status,
        String instituicaoNome,
        boolean somenteLeitura,
        Integer numeroSetEmAndamento,
        Long idSetEmAndamento,
        Map<String, List<String>> classificacoesPorFundamento,
        List<JogadorEstatisticasDTO> jogadores
) {
    public static PainelEstatisticasDTO de(EventoEsportivo evento, SetPartida setAtual,
                                           List<Jogador> elenco, List<Estatistica> estatisticas) {
        Map<Long, List<Estatistica>> porJogador = estatisticas.stream()
                .collect(Collectors.groupingBy(e -> e.getJogador().getId()));

        List<JogadorEstatisticasDTO> jogadoresDTO = elenco.stream()
                .map(j -> JogadorEstatisticasDTO.de(j, porJogador.getOrDefault(j.getId(), List.of())))
                .toList();

        Map<String, List<String>> classificacoes = new LinkedHashMap<>();
        for (Fundamento f : Fundamento.values()) {
            classificacoes.put(f.name(), f.getClassificacoes());
        }

        return new PainelEstatisticasDTO(
                evento.getId(),
                evento.getTipo(),
                evento.getDataHora(),
                evento.getLocal(),
                evento.getAdversario(),
                evento.getStatus(),
                evento.getInstituicao().getNome(),
                !evento.estaAberto(),
                setAtual != null ? setAtual.getNumero() : null,
                setAtual != null ? setAtual.getId() : null,
                classificacoes,
                jogadoresDTO
        );
    }
}