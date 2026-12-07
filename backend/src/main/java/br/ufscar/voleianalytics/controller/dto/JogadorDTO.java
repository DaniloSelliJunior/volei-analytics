package br.ufscar.voleianalytics.controller.dto;

import java.time.LocalDate;
import java.util.List;

import br.ufscar.voleianalytics.model.Jogador;
import br.ufscar.voleianalytics.model.Posicao;

/** Um jogador do elenco (TR.01). A senha nunca é devolvida. */
public record JogadorDTO(Long id, String nome, String apelido, Posicao posicao, List<Posicao> posicoesSecundarias,
                         int numeroCamisa, String email, String tamanhoCamisa, LocalDate dataNascimento,
                         String descricao, boolean ativo) {

    public static JogadorDTO de(Jogador j) {
        return new JogadorDTO(j.getId(), j.getNome(), j.getApelido(), j.getPosicao(), j.getPosicoesSecundarias(),
                j.getNumeroCamisa(), j.getUsuario() == null ? null : j.getUsuario().getEmail(),
                j.getTamanhoCamisa(), j.getDataNascimento(), j.getDescricao(), j.isAtivo());
    }
}
