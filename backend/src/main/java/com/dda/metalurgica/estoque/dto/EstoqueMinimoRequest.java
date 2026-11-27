package com.dda.metalurgica.estoque.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record EstoqueMinimoRequest(@NotNull @Min(0) Integer estoqueMinimo) {
}