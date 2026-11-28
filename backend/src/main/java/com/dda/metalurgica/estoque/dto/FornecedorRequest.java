package com.dda.metalurgica.estoque.dto;

import com.dda.metalurgica.estoque.validation.CnpjValido;
import jakarta.validation.constraints.*;

public record FornecedorRequest(
        @NotBlank @Size(min = 2, max = 120) String nome,
        @Pattern(regexp = "^\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}$") @CnpjValido String cnpj,
        @Email @Size(max = 255) String email,
        @Size(max = 20) String telefone,
        @Size(max = 255) String endereco,
        Boolean ativo
) {
}