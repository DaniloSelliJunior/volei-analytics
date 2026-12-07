package br.ufscar.voleianalytics.controller.dto;

import br.ufscar.voleianalytics.model.Jogador;
import br.ufscar.voleianalytics.model.Posicao;

/** J.01: cabeçalho do painel do jogador (nome, camisa, posição e instituição). */
public record JogadorResumoDTO(Long id, String nome, int numeroCamisa, Posicao posicao, String instituicaoNome) {

    public static JogadorResumoDTO de(Jogador jogador) {
        return new JogadorResumoDTO(jogador.getId(), jogador.getNome(), jogador.getNumeroCamisa(),
                jogador.getPosicao(),
                jogador.getInstituicao() == null ? null : jogador.getInstituicao().getNome());
    }
}
