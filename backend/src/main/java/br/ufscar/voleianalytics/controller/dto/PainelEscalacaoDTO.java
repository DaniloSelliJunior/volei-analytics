package br.ufscar.voleianalytics.controller.dto;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import br.ufscar.voleianalytics.model.Escalacao;
import br.ufscar.voleianalytics.model.EventoEsportivo;
import br.ufscar.voleianalytics.model.Jogador;
import br.ufscar.voleianalytics.model.PosicaoQuadra;

/** Resposta da TR.07: tudo o que a EscalacaoView precisa para exibir e editar a escalação. */
public record PainelEscalacaoDTO(EventoResumoDTO evento,
                                 boolean elencoSuficiente,
                                 int minimoJogadores,
                                 boolean somenteLeitura,
                                 LocalDateTime dataDefinicao,
                                 List<PosicaoQuadraDTO> posicoes,
                                 List<JogadorEscalacaoDTO> jogadoresAtivos,
                                 List<ItemEscalacaoDTO> itens) {

    public static final int MINIMO_JOGADORES_ATIVOS = 6;

    public static PainelEscalacaoDTO de(EventoEsportivo evento, List<Jogador> jogadoresAtivos, Escalacao escalacao) {
        return new PainelEscalacaoDTO(
                EventoResumoDTO.de(evento),
                jogadoresAtivos.size() >= MINIMO_JOGADORES_ATIVOS,
                MINIMO_JOGADORES_ATIVOS,
                !evento.estaAberto(),
                escalacao != null ? escalacao.getDataDefinicao() : null,
                Arrays.stream(PosicaoQuadra.values()).map(PosicaoQuadraDTO::de).toList(),
                jogadoresAtivos.stream().map(JogadorEscalacaoDTO::de).toList(),
                escalacao != null ? escalacao.getItens().stream().map(ItemEscalacaoDTO::de).toList() : List.of()
        );
    }
}
