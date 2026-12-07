package br.ufscar.voleianalytics.controller.dto;

import java.util.List;

import br.ufscar.voleianalytics.model.Instituicao;
import br.ufscar.voleianalytics.model.Jogador;

/** Resposta do GET /api/jogadores (TR.01): o elenco da Instituição do Treinador. */
public record ElencoDTO(Long instituicaoId, String instituicaoNome, List<JogadorDTO> jogadores) {

    public static ElencoDTO de(Instituicao instituicao, List<Jogador> jogadores) {
        return new ElencoDTO(instituicao.getId(), instituicao.getNome(),
                jogadores.stream().map(JogadorDTO::de).toList());
    }
}
