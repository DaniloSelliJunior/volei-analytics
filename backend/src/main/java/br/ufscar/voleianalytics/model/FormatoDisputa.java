package br.ufscar.voleianalytics.model;

/** Formato de disputa de uma Partida (TR.02 RN-3; TR.04 RN-1). */
public enum FormatoDisputa {
    SET_UNICO(1, 1),
    MELHOR_DE_3(3, 2),
    MELHOR_DE_5(5, 3);

    private final int maximoDeSets;
    private final int setsParaVencer;

    FormatoDisputa(int maximoDeSets, int setsParaVencer) {
        this.maximoDeSets = maximoDeSets;
        this.setsParaVencer = setsParaVencer;
    }

    public int getMaximoDeSets() {
        return maximoDeSets;
    }

    public int getSetsParaVencer() {
        return setsParaVencer;
    }
}
