package br.ufscar.voleianalytics.model;

/** Perfil sem permissão para a ação (RNG-1, RNF-8). O controller converte em HTTP 403. */
public class PermissaoNegadaException extends RuntimeException {
    public PermissaoNegadaException(String mensagem) {
        super(mensagem);
    }
}
