package br.ufscar.voleianalytics.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

/**
 * Evento Esportivo: Treino ou Partida (TR.02).
 * Estados: ABERTO -> ENCERRADO | CANCELADO (ver diagrama de estados).
 */
@Entity
public class EventoEsportivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEvento tipo;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false)
    private String local;

    /** Nome do adversário (TR.06 pode trocar por um vínculo mais rico). */
    private String adversario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusEvento status = StatusEvento.ABERTO;

    /** Obrigatório para Partida, nulo para Treino (TR.02 RN-3). */
    @Enumerated(EnumType.STRING)
    private FormatoDisputa formato;

    @ManyToOne(optional = false)
    private Instituicao instituicao;

    @ManyToOne
    private Usuario criadoPor;

    @OneToMany(mappedBy = "evento", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("numero ASC")
    private List<SetPartida> sets = new ArrayList<>();

    protected EventoEsportivo() {
    }

    public EventoEsportivo(TipoEvento tipo, LocalDateTime dataHora, String local, String adversario,
                           FormatoDisputa formato, Instituicao instituicao, Usuario criadoPor) {
        if (tipo == TipoEvento.PARTIDA && formato == null) {
            throw new RegraNegocioException("Uma Partida precisa de formato de disputa.");
        }
        this.tipo = tipo;
        this.dataHora = dataHora;
        this.local = local;
        this.adversario = adversario;
        this.formato = tipo == TipoEvento.PARTIDA ? formato : null;
        this.instituicao = instituicao;
        this.criadoPor = criadoPor;
    }

    // ---------- Regras de estado do evento ----------

    public boolean estaAberto() {
        return status == StatusEvento.ABERTO;
    }

    public boolean ehPartida() {
        return tipo == TipoEvento.PARTIDA;
    }

    // ---------- TR.10: andamento dos sets ----------

    /** Set com status EM_ANDAMENTO, ou null se não houver (TR.10 RN-2). */
    public SetPartida obterSetEmAndamento() {
        for (SetPartida set : sets) {
            if (set.getStatus() == StatusSet.EM_ANDAMENTO) {
                return set;
            }
        }
        return null;
    }

    public int contarSetsVencidos(LadoVencedor lado) {
        int total = 0;
        for (SetPartida set : sets) {
            if (set.getStatus() == StatusSet.ENCERRADO && set.getVencedor() == lado) {
                total++;
            }
        }
        return total;
    }

    /** O formato de disputa foi atingido quando um dos lados venceu os sets necessários (TR.04 RN-1, TR.10 RN-3). */
    public boolean formatoConcluido() {
        if (!ehPartida()) {
            return false;
        }
        int necessarios = formato.getSetsParaVencer();
        return contarSetsVencidos(LadoVencedor.EQUIPE) >= necessarios
                || contarSetsVencidos(LadoVencedor.ADVERSARIO) >= necessarios;
    }

    /** Cria o próximo set da Partida já com status EM_ANDAMENTO (TR.10 RN-1 e RN-3). */
    public SetPartida criarProximoSet() {
        if (!ehPartida()) {
            throw new RegraNegocioException("Somente Partidas possuem sets.");
        }
        if (!estaAberto()) {
            throw new RegraNegocioException("A partida não está Aberta.");
        }
        if (obterSetEmAndamento() != null) {
            throw new RegraNegocioException("Já existe um set em andamento. Encerre-o antes de iniciar outro.");
        }
        if (formatoConcluido()) {
            throw new RegraNegocioException("O formato de disputa já foi atingido. Não é possível iniciar outro set.");
        }
        SetPartida novo = new SetPartida(sets.size() + 1, this);
        sets.add(novo);
        return novo;
    }

    /**
     * TR.10 RN-1: encerra o set em andamento com o placar informado.
     * As regras do placar (sem empate, sem negativo) ficam em SetPartida.encerrar.
     */
    public SetPartida encerrarSetEmAndamento(int pontosEquipe, int pontosAdversario) {
        if (!estaAberto()) {
            throw new RegraNegocioException("A partida não está Aberta.");
        }
        SetPartida setAtual = obterSetEmAndamento();
        if (setAtual == null) {
            throw new RegraNegocioException("Não há set em andamento para encerrar nesta partida.");
        }
        setAtual.encerrar(pontosEquipe, pontosAdversario);
        return setAtual;
    }

    // ---------- Getters ----------

    public Long getId() { return id; }
    public TipoEvento getTipo() { return tipo; }
    public LocalDateTime getDataHora() { return dataHora; }
    public String getLocal() { return local; }
    public String getAdversario() { return adversario; }
    public StatusEvento getStatus() { return status; }
    public FormatoDisputa getFormato() { return formato; }
    public Instituicao getInstituicao() { return instituicao; }
    public Usuario getCriadoPor() { return criadoPor; }

    public List<SetPartida> getSets() {
        return Collections.unmodifiableList(sets);
    }

    // ---------- TR.04: encerrar / cancelar ----------

    /**
     * Encerra o evento (TR.04 RN-1). Para Partida exige o formato concluído.
     * Para Treino, quem chama deve garantir que há ao menos um registro (precisa do EstatisticaDAO).
     */
    public void encerrar() {
        if (!estaAberto()) {
            throw new RegraNegocioException("O evento não está Aberto.");
        }
        if (ehPartida() && !formatoConcluido()) {
            throw new RegraNegocioException("O formato de disputa ainda não foi concluído.");
        }
        status = StatusEvento.ENCERRADO;
    }

    /** Cancela o evento (TR.04 RN-2). */
    public void cancelar() {
        if (!estaAberto()) {
            throw new RegraNegocioException("O evento não está Aberto.");
        }
        status = StatusEvento.CANCELADO;
    }
}
