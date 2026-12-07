package br.ufscar.voleianalytics.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

/** Jogador do elenco de uma Instituição (TR.01). */
@Entity
public class Jogador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    private String apelido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Posicao posicao;

    @Column(nullable = false)
    private int numeroCamisa;

    private String tamanhoCamisa;
    private LocalDate dataNascimento;

    /** TR.01 RN-3: jogador com estatísticas não é excluído, só desativado. */
    private boolean ativo = true;

    @ManyToOne(optional = false)
    private Instituicao instituicao;

    /** Conta de login do jogador (perfil JOGADOR), usada na J.01. */
    @OneToOne
    private Usuario usuario;

    // ---------- TR.01: campos acrescentados ----------

    /** TR.01 RN-1: "Descrição pessoal" (opcional). */
    @Column(length = 500)
    private String descricao;

    /**
     * TR.01 RN-1: "Posições" no plural. A posição principal continua em {@code posicao}
     * (usada pela TR.03, TR.07 e J.01); as demais posições em que o atleta joga ficam aqui.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "jogador_posicao_secundaria")
    @Enumerated(EnumType.STRING)
    @Column(name = "posicao")
    private Set<Posicao> posicoesSecundarias = new LinkedHashSet<>();

    protected Jogador() {
    }

    public Jogador(String nome, String apelido, Posicao posicao, int numeroCamisa, Instituicao instituicao, Usuario usuario) {
        this.nome = nome;
        this.apelido = apelido;
        this.posicao = posicao;
        this.numeroCamisa = numeroCamisa;
        this.instituicao = instituicao;
        this.usuario = usuario;
    }

    /** TR.01: cadastro completo feito pelo Treinador (RN-1 já validada em validarDadosObrigatorios). */
    public Jogador(String nome, String apelido, Posicao posicao, Collection<Posicao> posicoesSecundarias,
                   int numeroCamisa, String tamanhoCamisa, LocalDate dataNascimento, String descricao,
                   Instituicao instituicao, Usuario usuario) {
        this(nome.trim(), textoOpcional(apelido), posicao, numeroCamisa, instituicao, usuario);
        this.tamanhoCamisa = tamanhoCamisa.trim();
        this.dataNascimento = dataNascimento;
        this.descricao = textoOpcional(descricao);
        if (posicoesSecundarias != null) {
            for (Posicao p : posicoesSecundarias) {
                if (p != null && p != posicao) {
                    this.posicoesSecundarias.add(p);
                }
            }
        }
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getApelido() { return apelido; }
    public Posicao getPosicao() { return posicao; }
    public int getNumeroCamisa() { return numeroCamisa; }
    public String getTamanhoCamisa() { return tamanhoCamisa; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public boolean isAtivo() { return ativo; }
    public Instituicao getInstituicao() { return instituicao; }
    public Usuario getUsuario() { return usuario; }

    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    // ---------- TR.01: regras de negócio ----------

    public String getDescricao() { return descricao; }

    /** Posições secundárias na ordem do enum (Levantador, Oposto, Ponteiro, Central, Líbero). */
    public List<Posicao> getPosicoesSecundarias() {
        return posicoesSecundarias.stream().sorted().toList();
    }

    /**
     * TR.01 RN-1: Nome, Posições, Número da Camisa, E-mail, Senha, Tamanho da Camisa e
     * Data de Nascimento são obrigatórios. Apelido e Descrição pessoal são opcionais.
     * E-mail e senha ficam no Usuario do jogador, por isso entram como parâmetros.
     */
    public static void validarDadosObrigatorios(String nome, Posicao posicao, Integer numeroCamisa, String email,
                                                String senha, String tamanhoCamisa, LocalDate dataNascimento) {
        List<String> faltando = new ArrayList<>();
        if (vazio(nome)) faltando.add("Nome");
        if (posicao == null) faltando.add("Posição principal");
        if (numeroCamisa == null) faltando.add("Número da Camisa");
        if (vazio(email)) faltando.add("E-mail");
        if (vazio(senha)) faltando.add("Senha");
        if (vazio(tamanhoCamisa)) faltando.add("Tamanho da Camisa");
        if (dataNascimento == null) faltando.add("Data de Nascimento");
        if (!faltando.isEmpty()) {
            throw new RegraNegocioException("Preencha os campos obrigatórios: " + String.join(", ", faltando) + ".");
        }
    }

    /** TR.01 RN-3: jogador com estatísticas vinculadas não pode ser excluído, só desativado. */
    public void validarExclusao(boolean possuiEstatisticas, boolean estaEscalado) {
        if (possuiEstatisticas) {
            throw new RegraNegocioException(nome + " possui estatísticas vinculadas em jogos passados e não pode "
                    + "ser excluído. Você pode apenas desativar o atleta.");
        }
        if (estaEscalado) {
            throw new RegraNegocioException(nome + " está em uma escalação de partida e não pode ser excluído. "
                    + "Você pode apenas desativar o atleta.");
        }
    }

    /** TR.01 RN-3: desativa o atleta. Um jogador desativado libera o número da camisa (RN-2). */
    public void desativar() {
        if (!ativo) {
            throw new RegraNegocioException(nome + " já está desativado.");
        }
        ativo = false;
    }

    /** PC-1: o Treinador só gerencia jogadores da própria Instituição. */
    public boolean pertenceA(Instituicao outra) {
        return outra != null && instituicao != null && instituicao.getId() != null
                && instituicao.getId().equals(outra.getId());
    }

    private static boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }

    private static String textoOpcional(String texto) {
        return vazio(texto) ? null : texto.trim();
    }
}
