package br.ufscar.voleianalytics.controller.dto;

import br.ufscar.voleianalytics.model.Jogador;
import br.ufscar.voleianalytics.model.Posicao;

public record JogadorEscalacaoDTO(Long id, String nome, String apelido, Posicao posicao, int numeroCamisa) {

    public static JogadorEscalacaoDTO de(Jogador j) {
        return new JogadorEscalacaoDTO(j.getId(), j.getNome(), j.getApelido(), j.getPosicao(), j.getNumeroCamisa());
    }
}
