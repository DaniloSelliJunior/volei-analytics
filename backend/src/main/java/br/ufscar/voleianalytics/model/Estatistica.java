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
 * Contador de um fundamento/classificação de um jogador em um evento (TR.03).
 * Entidade compartilhada: a TR.03 escreve, a J.01 e os gráficos leem.
 * A lógica de incrementar/decrementar e as validações ficam com a TR.03 (Hugo).
 */
@Entity
public class Estatistica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Jogador jogador;

    @ManyToOne(optional = false)
    private EventoEsportivo evento;

    /** Set em andamento no momento do registro (TR.10 RN-2). Nulo em Treinos. */
    @ManyToOne
    private SetPartida set;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Fundamento fundamento;

    /** Uma das classificações de Fundamento.getClassificacoes(). */
    @Column(nullable = false)
    private String classificacao;

    @Column(nullable = false)
    private int quantidade;

    protected Estatistica() {
    }

    public Estatistica(Jogador jogador, EventoEsportivo evento, SetPartida set,
                       Fundamento fundamento, String classificacao, int quantidade) {
        if (quantidade < 0) {
            throw new RegraNegocioException("A quantidade não pode ser negativa.");
        }
        validarFundamentoEClassificacao(jogador, fundamento, classificacao);
        this.jogador = jogador;
        this.evento = evento;
        this.set = set;
        this.fundamento = fundamento;
        this.classificacao = classificacao;
        this.quantidade = quantidade;
    }

    /**
     * Incrementa (+) ou decrementa (-) o contador, respeitando mínimo 0 (TR.03 RN-1),
     * fundamentos permitidos pela posição (TR.03 RN-2) e evento aberto (TR.03 RN-3).
     */
    public void atualizarContador(int delta) {
        if (!evento.estaAberto()) {
            throw new RegraNegocioException("Evento disponível apenas para leitura.");
        }
        validarFundamentoEClassificacao(jogador, fundamento, classificacao);
        this.quantidade = Math.max(0, this.quantidade + delta);
    }

    private static void validarFundamentoEClassificacao(Jogador jogador, Fundamento fundamento, String classificacao) {
        if (jogador == null || fundamento == null) {
            throw new RegraNegocioException("Jogador e fundamento são obrigatórios.");
        }
        if (!jogador.getPosicao().fundamentosPermitidos().contains(fundamento)) {
            throw new RegraNegocioException(
                    "O fundamento " + fundamento + " não é permitido para a posição " + jogador.getPosicao() + ".");
        }
        if (!fundamento.aceita(classificacao)) {
            throw new RegraNegocioException(
                    "Classificação '" + classificacao + "' inválida para o fundamento " + fundamento + ".");
        }
    }

    public Long getId() { return id; }
    public Jogador getJogador() { return jogador; }
    public EventoEsportivo getEvento() { return evento; }
    public SetPartida getSet() { return set; }
    public Fundamento getFundamento() { return fundamento; }
    public String getClassificacao() { return classificacao; }
    public int getQuantidade() { return quantidade; }

    protected void setQuantidade(int quantidade) { this.quantidade = quantidade; }
}