package com.dda.metalurgica.estoque.dto;

import com.dda.metalurgica.estoque.domain.Perfil;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        Perfil perfil,
        Boolean ativo
) {
}