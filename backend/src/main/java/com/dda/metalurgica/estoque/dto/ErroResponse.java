package com.dda.metalurgica.estoque.dto;

import java.time.Instant;
import java.util.List;

public record ErroResponse(
        Instant timestamp,
        Integer status,
        String erro,
        String mensagem,
        List<ValidacaoCampo> validacoes
) {
}