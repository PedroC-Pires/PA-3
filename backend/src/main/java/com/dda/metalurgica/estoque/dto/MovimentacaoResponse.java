package com.dda.metalurgica.estoque.dto;

import com.dda.metalurgica.estoque.domain.MotivoAjuste;
import com.dda.metalurgica.estoque.domain.SentidoAjuste;
import com.dda.metalurgica.estoque.domain.TipoMovimentacao;
import java.time.LocalDateTime;

public record MovimentacaoResponse(
        Long id,
        Long pastilhaId,
        String codigoPastilha,
        TipoMovimentacao tipo,
        Integer quantidade,
        String motivo,
        MotivoAjuste motivoAjuste,
        SentidoAjuste sentido,
        Long fornecedorId,
        Integer saldoAposMovimentacao,
        LocalDateTime dataHora,
        Long usuarioId,
        String nomeUsuario
) {
}