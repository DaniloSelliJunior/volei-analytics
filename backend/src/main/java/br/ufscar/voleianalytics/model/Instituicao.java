package br.ufscar.voleianalytics.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Instituição/equipe que usa a plataforma (AD.02). */
@Entity
public class Instituicao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nome;

    private String email;
    private String telefone;
    private String endereco;

    /** V.01 PC-1: eventos visíveis para visitantes. */
    private boolean eventosPublicos;

    protected Instituicao() {
    }

    public Instituicao(String nome, String email, String telefone, String endereco, boolean eventosPublicos) {
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.endereco = endereco;
        this.eventosPublicos = eventosPublicos;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }
    public String getEndereco() { return endereco; }
    public boolean isEventosPublicos() { return eventosPublicos; }
}
