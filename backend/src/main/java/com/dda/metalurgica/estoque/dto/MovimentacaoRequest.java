package com.dda.metalurgica.estoque.dto;

import com.dda.metalurgica.estoque.domain.MotivoAjuste;
import com.dda.metalurgica.estoque.domain.SentidoAjuste;
import com.dda.metalurgica.estoque.domain.TipoMovimentacao;
import com.dda.metalurgica.estoque.validation.MovimentacaoValida;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@MovimentacaoValida
public record MovimentacaoRequest(
        @NotNull Long pastilhaId,
        @NotNull TipoMovimentacao tipo,
        @NotNull @Min(1) Integer quantidade,
        @Size(max = 120) String motivo,
        MotivoAjuste motivoAjuste,
        SentidoAjuste sentido,
        Long fornecedorId
) {
}