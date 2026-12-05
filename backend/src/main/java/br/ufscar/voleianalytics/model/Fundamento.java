package br.ufscar.voleianalytics.model;

import java.util.List;

/** Fundamentos e suas classificações (RN-1 das regras globais / TR.03 RN-1). */
public enum Fundamento {
    DEFESA(List.of("Def", "Err_def")),
    PASSE(List.of("A", "B", "C", "D")),
    SAQUE(List.of("Flu", "ACE", "Via", "Cima", "Fora")),
    ATAQUE(List.of("Dentro", "Fora")),
    BLOQUEIO(List.of("Convertido", "Errado")),
    LEVANTAMENTO(List.of("Pipe", "Ponta", "Centro", "Oposto", "Errou"));

    private final List<String> classificacoes;

    Fundamento(List<String> classificacoes) {
        this.classificacoes = classificacoes;
    }

    public List<String> getClassificacoes() {
        return classificacoes;
    }

    public boolean aceita(String classificacao) {
        return classificacoes.contains(classificacao);
    }
}
