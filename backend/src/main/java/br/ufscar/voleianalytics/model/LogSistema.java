package br.ufscar.voleianalytics.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/**
 * Registro do log do sistema e do log de segurança (entidade compartilhada).
 * Use sempre LogSistemaDAO.registrar(...); não crie outra tabela de log.
 */
@Entity
public class LogSistema {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoLog tipo;

    @ManyToOne
    private Usuario usuario;

    /** Código curto da ação, ex.: "ESTATISTICA_INCREMENTO", "ACESSO_NEGADO_PAINEL". */
    @Column(nullable = false)
    private String acao;

    private String descricao;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    protected LogSistema() {
    }

    public LogSistema(TipoLog tipo, Usuario usuario, String acao, String descricao) {
        this.tipo = tipo;
        this.usuario = usuario;
        this.acao = acao;
        this.descricao = descricao;
        this.dataHora = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public TipoLog getTipo() { return tipo; }
    public Usuario getUsuario() { return usuario; }
    public String getAcao() { return acao; }
    public String getDescricao() { return descricao; }
    public LocalDateTime getDataHora() { return dataHora; }
}
