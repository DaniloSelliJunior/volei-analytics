package br.ufscar.voleianalytics.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;

/**
 * Escalação titular (6 posições de linha obrigatórias) e líbero opcional de uma Partida (TR.07).
 */
@Entity
public class Escalacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(unique = true)
    private EventoEsportivo evento;

    @Column(nullable = false)
    private LocalDateTime dataDefinicao;

    @OneToMany(mappedBy = "escalacao", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id ASC")
    private List<ItemEscalacao> itens = new ArrayList<>();

    protected Escalacao() {
    }

    public Escalacao(EventoEsportivo evento) {
        if (evento == null) {
            throw new RegraNegocioException("Evento é obrigatório para definir a escalação.");
        }
        if (!evento.ehPartida()) {
            throw new RegraNegocioException("Somente Partidas possuem escalação.");
        }
        this.evento = evento;
        this.dataDefinicao = LocalDateTime.now();
    }

    /** Adiciona um jogador em uma posição da quadra (TR.07). */
    public void adicionarItem(Jogador jogador, PosicaoQuadra posicaoQuadra) {
        if (jogador == null || posicaoQuadra == null) {
            throw new RegraNegocioException("Jogador e posição em quadra são obrigatórios.");
        }
        if (!jogador.isAtivo()) {
            throw new RegraNegocioException("O jogador " + jogador.getNome() + " está inativo e não pode ser escalado.");
        }
        if (!mesmaInstituicao(jogador.getInstituicao(), evento.getInstituicao())) {
            throw new PermissaoNegadaException("O jogador " + jogador.getNome() + " não pertence à instituição deste evento.");
        }
        for (ItemEscalacao existente : itens) {
            if (existente.getPosicaoQuadra() == posicaoQuadra) {
                throw new RegraNegocioException("A posição " + posicaoQuadra.getRotulo() + " foi informada mais de uma vez.");
            }
        }
        itens.add(new ItemEscalacao(this, jogador, posicaoQuadra));
    }

    /** Verifica se todas as 6 posições obrigatórias de linha foram preenchidas (TR.07 RN-1). */
    public boolean posicoesObrigatoriasPreenchidas() {
        Set<PosicaoQuadra> preenchidas = EnumSet.noneOf(PosicaoQuadra.class);
        for (ItemEscalacao item : itens) {
            preenchidas.add(item.getPosicaoQuadra());
        }
        return preenchidas.containsAll(PosicaoQuadra.obrigatorias());
    }

    /** Verifica se um mesmo jogador ocupa mais de uma posição na escalação (TR.07 RN-2). */
    public boolean possuiJogadorDuplicado() {
        Set<Object> vistos = new HashSet<>();
        for (ItemEscalacao item : itens) {
            Jogador j = item.getJogador();
            Object chave = j.getId() != null ? j.getId() : System.identityHashCode(j);
            if (!vistos.add(chave)) {
                return true;
            }
        }
        return false;
    }

    /** Valida todas as regras de negócio antes de persistir a escalação (TR.07 RN-1, RN-2, RNG-4). */
    public void validar() {
        if (!evento.ehPartida()) {
            throw new RegraNegocioException("Somente Partidas possuem escalação.");
        }
        if (!evento.estaAberto()) {
            throw new RegraNegocioException("A partida não está Aberta. Escalação disponível apenas para leitura.");
        }
        if (!posicoesObrigatoriasPreenchidas()) {
            throw new RegraNegocioException(
                    "Preencha todas as 6 posições obrigatórias de linha (Levantador, Oposto, Ponta 1, Ponta 2, Central 1 e Central 2).");
        }
        if (possuiJogadorDuplicado()) {
            throw new RegraNegocioException("Um mesmo jogador não pode ocupar mais de uma posição na escalação.");
        }
    }

    public void limparItens() {
        itens.clear();
    }

    public void atualizarDataDefinicao() {
        this.dataDefinicao = LocalDateTime.now();
    }

    private static boolean mesmaInstituicao(Instituicao a, Instituicao b) {
        if (a == null || b == null) {
            return false;
        }
        if (a.getId() != null && b.getId() != null) {
            return Objects.equals(a.getId(), b.getId());
        }
        return a == b;
    }

    public Long getId() {
        return id;
    }

    public EventoEsportivo getEvento() {
        return evento;
    }

    public LocalDateTime getDataDefinicao() {
        return dataDefinicao;
    }

    public List<ItemEscalacao> getItens() {
        return Collections.unmodifiableList(itens);
    }
}
