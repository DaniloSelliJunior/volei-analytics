package br.ufscar.voleianalytics.controller.dto;

import java.util.ArrayList;
import java.util.List;

import br.ufscar.voleianalytics.model.Estatistica;
import br.ufscar.voleianalytics.model.Fundamento;
import br.ufscar.voleianalytics.model.Jogador;

/**
 * J.01: painel de desempenho do jogador (UC-11).
 *
 * <p>{@code individuais}: gráficos exclusivos do próprio atleta, restritos aos fundamentos da
 * posição dele (RN-1). {@code equipe}: gráficos coletivos da Instituição com todos os fundamentos,
 * sem identificar nenhum jogador (RN-1). Cada gráfico traz os valores absolutos por classificação;
 * o percentual é calculado na tela a partir do total (gráficos de pizza com absoluto e percentual).</p>
 */
public record PainelJogadorDTO(
        JogadorResumoDTO jogador,
        List<GraficoFundamentoDTO> individuais,
        List<GraficoFundamentoDTO> equipe,
        boolean temDadosIndividuais,
        boolean temDadosEquipe
) {

    public static PainelJogadorDTO de(Jogador jogador, List<Estatistica> estatisticasIndividuais,
                                      List<Estatistica> estatisticasEquipe) {
        List<GraficoFundamentoDTO> individuais =
                gerarGraficos(estatisticasIndividuais, jogador.getPosicao().fundamentosPermitidos());
        List<GraficoFundamentoDTO> equipe =
                gerarGraficos(estatisticasEquipe, List.of(Fundamento.values()));

        return new PainelJogadorDTO(
                JogadorResumoDTO.de(jogador),
                individuais,
                equipe,
                possuiDados(individuais),
                possuiDados(equipe));
    }

    /** Soma as quantidades por classificação para cada fundamento informado. */
    private static List<GraficoFundamentoDTO> gerarGraficos(List<Estatistica> estatisticas,
                                                            List<Fundamento> fundamentos) {
        List<GraficoFundamentoDTO> graficos = new ArrayList<>();
        for (Fundamento fundamento : fundamentos) {
            List<FatiaDTO> fatias = new ArrayList<>();
            int total = 0;
            for (String classificacao : fundamento.getClassificacoes()) {
                int soma = estatisticas.stream()
                        .filter(e -> e.getFundamento() == fundamento && e.getClassificacao().equals(classificacao))
                        .mapToInt(Estatistica::getQuantidade)
                        .sum();
                fatias.add(new FatiaDTO(classificacao, soma));
                total += soma;
            }
            graficos.add(new GraficoFundamentoDTO(fundamento, total, fatias));
        }
        return graficos;
    }

    private static boolean possuiDados(List<GraficoFundamentoDTO> graficos) {
        return graficos.stream().anyMatch(grafico -> grafico.total() > 0);
    }
}
