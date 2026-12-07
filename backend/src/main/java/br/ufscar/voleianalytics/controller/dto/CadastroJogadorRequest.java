package br.ufscar.voleianalytics.controller.dto;

import java.time.LocalDate;
import java.util.List;

import br.ufscar.voleianalytics.model.Posicao;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * Corpo do POST /api/jogadores (TR.01). Os obrigatórios da RN-1 são conferidos no model
 * (Jogador.validarDadosObrigatorios); aqui ficam só as checagens de formato.
 */
public record CadastroJogadorRequest(
        String nome,
        String apelido,
        Posicao posicao,
        List<Posicao> posicoesSecundarias,
        @Min(value = 0, message = "o número da camisa não pode ser negativo") Integer numeroCamisa,
        @Email(message = "informe um e-mail válido") String email,
        String senha,
        String tamanhoCamisa,
        LocalDate dataNascimento,
        @Size(max = 500, message = "a descrição pode ter no máximo 500 caracteres") String descricao) {
}
