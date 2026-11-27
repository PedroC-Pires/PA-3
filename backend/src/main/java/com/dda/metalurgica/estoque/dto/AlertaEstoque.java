package com.dda.metalurgica.estoque.dto;

import com.dda.metalurgica.estoque.domain.SituacaoAlerta;

public record AlertaEstoque(
        Long pastilhaId,
        String codigo,
        String descricao,
        Integer saldoAtual,
        Integer estoqueMinimo,
        Integer quantidadeFaltante,
        SituacaoAlerta situacao
) {
}