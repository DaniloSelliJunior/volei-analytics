package br.ufscar.voleianalytics.model;

import java.util.List;

/**
 * Posições da formação em quadra na escalação da partida (TR.07 RN-1).
 * As 6 posições de linha são obrigatórias; o Líbero é opcional.
 */
public enum PosicaoQuadra {
    LEVANTADOR("Levantador", true),
    OPOSTO("Oposto", true),
    PONTA_1("Ponta 1", true),
    PONTA_2("Ponta 2", true),
    CENTRAL_1("Central 1", true),
    CENTRAL_2("Central 2", true),
    LIBERO("Líbero", false);

    private final String rotulo;
    private final boolean obrigatoria;

    PosicaoQuadra(String rotulo, boolean obrigatoria) {
        this.rotulo = rotulo;
        this.obrigatoria = obrigatoria;
    }

    public String getRotulo() {
        return rotulo;
    }

    public boolean isObrigatoria() {
        return obrigatoria;
    }

    public static List<PosicaoQuadra> obrigatorias() {
        return List.of(LEVANTADOR, OPOSTO, PONTA_1, PONTA_2, CENTRAL_1, CENTRAL_2);
    }
}
