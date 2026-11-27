package com.dda.metalurgica.estoque.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "pastilhas")
public class Pastilha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false, length = 120)
    private String descricao;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "fabricante_id", nullable = false)
    private Fabricante fabricante;

    @Column(length = 120)
    private String aplicacao;

    @Column(name = "estoque_minimo", nullable = false)
    private int estoqueMinimo;

    @Column(name = "saldo_atual", nullable = false)
    private int saldoAtual;

    @Column(nullable = false)
    private boolean ativo = true;

    protected Pastilha() {
    }

    public Pastilha(String codigo, String descricao, Fabricante fabricante, String aplicacao,
                    int estoqueMinimo, boolean ativo) {
        this.codigo = codigo;
        this.descricao = descricao;
        this.fabricante = fabricante;
        this.aplicacao = aplicacao;
        this.estoqueMinimo = estoqueMinimo;
        this.ativo = ativo;
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getDescricao() { return descricao; }
    public Fabricante getFabricante() { return fabricante; }
    public String getAplicacao() { return aplicacao; }
    public int getEstoqueMinimo() { return estoqueMinimo; }
    public int getSaldoAtual() { return saldoAtual; }
    public boolean isAtivo() { return ativo; }

    public void setCodigo(String codigo) { this.codigo = codigo; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public void setFabricante(Fabricante fabricante) { this.fabricante = fabricante; }
    public void setAplicacao(String aplicacao) { this.aplicacao = aplicacao; }
    public void setEstoqueMinimo(int estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public void ajustarSaldo(int delta) {
        this.saldoAtual += delta;
    }
}