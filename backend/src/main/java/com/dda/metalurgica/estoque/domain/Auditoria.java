package com.dda.metalurgica.estoque.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditorias")
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_hora", nullable = false, updatable = false)
    private LocalDateTime dataHora;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AcaoAuditoria acao;

    @Column(nullable = false, length = 80)
    private String recurso;

    @Column(length = 500)
    private String detalhes;

    protected Auditoria() {
    }

    public Auditoria(Usuario usuario, AcaoAuditoria acao, String recurso, String detalhes) {
        this.usuario = usuario;
        this.acao = acao;
        this.recurso = recurso;
        this.detalhes = detalhes;
        this.dataHora = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public LocalDateTime getDataHora() { return dataHora; }
    public Usuario getUsuario() { return usuario; }
    public AcaoAuditoria getAcao() { return acao; }
    public String getRecurso() { return recurso; }
    public String getDetalhes() { return detalhes; }
}