package com.dda.metalurgica.estoque.dto;

public record RelatorioReposicao(
        Long pastilhaId,
        String codigo,
        String descricao,
        Integer saldoAtual,
        Integer estoqueMinimo,
        Integer quantidadeReposicao
) {
}