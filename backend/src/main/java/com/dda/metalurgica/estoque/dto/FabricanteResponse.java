package com.dda.metalurgica.estoque.dto;

public record FabricanteResponse(
        Long id,
        String nome,
        String cnpj,
        String email,
        String telefone,
        Boolean ativo
) {
}