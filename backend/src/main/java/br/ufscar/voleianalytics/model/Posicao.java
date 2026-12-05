package br.ufscar.voleianalytics.model;

import java.util.List;

/** Posições dos jogadores e fundamentos permitidos em cada uma (RN-2 das regras globais / TR.03 RN-2). */
public enum Posicao {
    LEVANTADOR, OPOSTO, PONTEIRO, CENTRAL, LIBERO;

    public List<Fundamento> fundamentosPermitidos() {
        switch (this) {
            case LIBERO:
                return List.of(Fundamento.DEFESA, Fundamento.PASSE);
            case LEVANTADOR:
                return List.of(Fundamento.LEVANTAMENTO, Fundamento.PASSE, Fundamento.SAQUE,
                        Fundamento.ATAQUE, Fundamento.BLOQUEIO);
            default:
                return List.of(Fundamento.DEFESA, Fundamento.PASSE, Fundamento.SAQUE,
                        Fundamento.ATAQUE, Fundamento.BLOQUEIO);
        }
    }
}
