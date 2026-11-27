package com.dda.metalurgica.estoque.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimentacoes")
public class Movimentacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "pastilha_id", nullable = false)
    private Pastilha pastilha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoMovimentacao tipo;

    @Column(nullable = false)
    private Integer quantidade;

    @Column(length = 120)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo_ajuste", length = 30)
    private MotivoAjuste motivoAjuste;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private SentidoAjuste sentido;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fornecedor_id")
    private Fornecedor fornecedor;

    @Column(name = "saldo_apos_movimentacao", nullable = false)
    private Integer saldoAposMovimentacao;

    @Column(name = "data_hora", nullable = false, updatable = false)
    private LocalDateTime dataHora;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    protected Movimentacao() {
    }

    public Movimentacao(Pastilha pastilha, TipoMovimentacao tipo, Integer quantidade,
                        String motivo, MotivoAjuste motivoAjuste, SentidoAjuste sentido,
                        Fornecedor fornecedor, Integer saldoAposMovimentacao, Usuario usuario) {
        this.pastilha = pastilha;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.motivo = motivo;
        this.motivoAjuste = motivoAjuste;
        this.sentido = sentido;
        this.fornecedor = fornecedor;
        this.saldoAposMovimentacao = saldoAposMovimentacao;
        this.usuario = usuario;
        this.dataHora = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Pastilha getPastilha() { return pastilha; }
    public TipoMovimentacao getTipo() { return tipo; }
    public Integer getQuantidade() { return quantidade; }
    public String getMotivo() { return motivo; }
    public MotivoAjuste getMotivoAjuste() { return motivoAjuste; }
    public SentidoAjuste getSentido() { return sentido; }
    public Fornecedor getFornecedor() { return fornecedor; }
    public Integer getSaldoAposMovimentacao() { return saldoAposMovimentacao; }
    public LocalDateTime getDataHora() { return dataHora; }
    public Usuario getUsuario() { return usuario; }
}