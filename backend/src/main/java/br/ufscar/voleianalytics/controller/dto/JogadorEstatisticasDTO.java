package br.ufscar.voleianalytics.controller.dto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import br.ufscar.voleianalytics.model.Estatistica;
import br.ufscar.voleianalytics.model.Fundamento;
import br.ufscar.voleianalytics.model.Jogador;
import br.ufscar.voleianalytics.model.Posicao;

public record JogadorEstatisticasDTO(
        Long id,
        String nome,
        String apelido,
        int numeroCamisa,
        Posicao posicao,
        List<Fundamento> fundamentosPermitidos,
        Map<String, Map<String, Integer>> contadores
) {
    public static JogadorEstatisticasDTO de(Jogador jogador, List<Estatistica> estatisticasDoJogador) {
        List<Fundamento> permitidos = jogador.getPosicao().fundamentosPermitidos();
        Map<String, Map<String, Integer>> mapa = new LinkedHashMap<>();

        for (Fundamento f : permitidos) {
            Map<String, Integer> classificacoes = new LinkedHashMap<>();
            for (String c : f.getClassificacoes()) {
                classificacoes.put(c, 0);
            }
            mapa.put(f.name(), classificacoes);
        }

        for (Estatistica e : estatisticasDoJogador) {
            Map<String, Integer> doFundamento = mapa.get(e.getFundamento().name());
            if (doFundamento != null && doFundamento.containsKey(e.getClassificacao())) {
                doFundamento.put(e.getClassificacao(), e.getQuantidade());
            }
        }

        return new JogadorEstatisticasDTO(
                jogador.getId(),
                jogador.getNome(),
                jogador.getApelido(),
                jogador.getNumeroCamisa(),
                jogador.getPosicao(),
                permitidos,
                mapa
        );
    }
}