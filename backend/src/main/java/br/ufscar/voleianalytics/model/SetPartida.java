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
 * Set (parcial) de uma Partida (TR.10).
 * Estados: EM_ANDAMENTO -> ENCERRADO (ver diagrama de estados).
 */
@Entity
public class SetPartida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int numero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusSet status = StatusSet.EM_ANDAMENTO;

    private Integer pontosEquipe;
    private Integer pontosAdversario;

    @ManyToOne(optional = false)
    private EventoEsportivo evento;

    protected SetPartida() {
    }

    /** Criado por EventoEsportivo.criarProximoSet(). */
    SetPartida(int numero, EventoEsportivo evento) {
        this.numero = numero;
        this.evento = evento;
    }

    /** Encerra o set registrando o placar da parcial (TR.10 RN-1). */
    public void encerrar(int pontosEquipe, int pontosAdversario) {
        if (status != StatusSet.EM_ANDAMENTO) {
            throw new RegraNegocioException("O set " + numero + " já está encerrado.");
        }
        if (pontosEquipe < 0 || pontosAdversario < 0) {
            throw new RegraNegocioException("O placar não pode ser negativo.");
        }
        if (pontosEquipe == pontosAdversario) {
            throw new RegraNegocioException("Um set não termina empatado. Informe o placar final.");
        }
        this.pontosEquipe = pontosEquipe;
        this.pontosAdversario = pontosAdversario;
        this.status = StatusSet.ENCERRADO;
    }

    /** Lado vencedor, ou null enquanto o set está em andamento. */
    public LadoVencedor getVencedor() {
        if (status != StatusSet.ENCERRADO) {
            return null;
        }
        return pontosEquipe > pontosAdversario ? LadoVencedor.EQUIPE : LadoVencedor.ADVERSARIO;
    }

    public Long getId() { return id; }
    public int getNumero() { return numero; }
    public StatusSet getStatus() { return status; }
    public Integer getPontosEquipe() { return pontosEquipe; }
    public Integer getPontosAdversario() { return pontosAdversario; }
    public EventoEsportivo getEvento() { return evento; }
}
