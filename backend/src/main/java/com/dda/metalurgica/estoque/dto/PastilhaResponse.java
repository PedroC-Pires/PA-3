package com.dda.metalurgica.estoque.dto;

public record PastilhaResponse(
        Long id,
        String codigo,
        String descricao,
        Long fabricanteId,
        String aplicacao,
        Integer estoqueMinimo,
        Integer saldoAtual,
        Boolean ativo
) {
}