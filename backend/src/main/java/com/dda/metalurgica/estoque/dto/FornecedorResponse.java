package com.dda.metalurgica.estoque.dto;

public record FornecedorResponse(
        Long id,
        String nome,
        String cnpj,
        String email,
        String telefone,
        String endereco,
        Boolean ativo
) {
}