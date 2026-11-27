package com.dda.metalurgica.estoque.dto;

import com.dda.metalurgica.estoque.domain.Perfil;
import jakarta.validation.constraints.*;

public record UsuarioRequest(
        @NotBlank @Size(min = 3, max = 120) String nome,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(min = 6, max = 100) String senha,
        @NotNull Perfil perfil,
        Boolean ativo
) {
}