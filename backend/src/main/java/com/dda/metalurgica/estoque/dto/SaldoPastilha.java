package com.dda.metalurgica.estoque.dto;

import com.dda.metalurgica.estoque.domain.SituacaoSaldo;

public record SaldoPastilha(
        Long pastilhaId,
        String codigo,
        String descricao,
        Integer saldoAtual,
        SituacaoSaldo situacao
) {
}