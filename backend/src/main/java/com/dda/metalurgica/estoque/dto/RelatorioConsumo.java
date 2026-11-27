package com.dda.metalurgica.estoque.dto;

import java.time.LocalDate;

public record RelatorioConsumo(
        Long pastilhaId,
        String codigo,
        String descricao,
        Integer quantidadeConsumida,
        LocalDate dataInicio,
        LocalDate dataFim
) {
}