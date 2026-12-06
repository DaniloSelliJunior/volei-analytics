package br.ufscar.voleianalytics.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/**
 * Item individual da escalação associando uma posição em quadra a um jogador (TR.07).
 */
@Entity
public class ItemEscalacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Escalacao escalacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PosicaoQuadra posicaoQuadra;

    @ManyToOne(optional = false)
    private Jogador jogador;

    protected ItemEscalacao() {
    }

    ItemEscalacao(Escalacao escalacao, Jogador jogador, PosicaoQuadra posicaoQuadra) {
        this.escalacao = escalacao;
        this.jogador = jogador;
        this.posicaoQuadra = posicaoQuadra;
    }

    public Long getId() {
        return id;
    }

    public Escalacao getEscalacao() {
        return escalacao;
    }

    public PosicaoQuadra getPosicaoQuadra() {
        return posicaoQuadra;
    }

    public Jogador getJogador() {
        return jogador;
    }
}
