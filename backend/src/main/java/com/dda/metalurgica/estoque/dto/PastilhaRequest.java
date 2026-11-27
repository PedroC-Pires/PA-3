package com.dda.metalurgica.estoque.dto;

import jakarta.validation.constraints.*;

public record PastilhaRequest(
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9_\\-]{3,30}$") String codigo,
        @NotBlank @Size(min = 3, max = 120) String descricao,
        @NotNull Long fabricanteId,
        @Size(max = 120) String aplicacao,
        @NotNull @Min(0) Integer estoqueMinimo,
        Boolean ativo
) {
}