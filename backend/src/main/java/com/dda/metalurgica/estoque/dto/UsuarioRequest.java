package com.dda.metalurgica.estoque.dto;

import com.dda.metalurgica.estoque.domain.Perfil;
import jakarta.validation.constraints.*;

public record UsuarioRequest(
        @NotBlank @Size(min = 3, max = 120) String nome,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(min = 6, max = 100)
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{6,100}$",
                 message = "A senha deve conter pelo menos uma letra e um número.") String senha,
        @NotNull Perfil perfil,
        Boolean ativo
) {
}