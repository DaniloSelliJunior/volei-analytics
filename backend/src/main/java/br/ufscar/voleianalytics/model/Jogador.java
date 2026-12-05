package br.ufscar.voleianalytics.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
}
