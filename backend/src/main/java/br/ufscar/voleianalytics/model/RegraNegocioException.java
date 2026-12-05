package br.ufscar.voleianalytics.model;

/**
 * Violação de uma regra de negócio (RN/RNG da documentação).
 * O controller converte em HTTP 422 com {"erro": mensagem}.
 */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
