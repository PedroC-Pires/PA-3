package com.dda.metalurgica.estoque.dto;

public record LoginResponse(
        String token,
        String tipo,
        Long expiraEm,
        UsuarioResponse usuario
) {
}