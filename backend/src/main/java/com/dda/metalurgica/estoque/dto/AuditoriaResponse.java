package com.dda.metalurgica.estoque.dto;

import com.dda.metalurgica.estoque.domain.AcaoAuditoria;
import java.time.LocalDateTime;

public record AuditoriaResponse(
        Long id,
        LocalDateTime dataHora,
        Long usuarioId,
        String nomeUsuario,
        AcaoAuditoria acao,
        String recurso,
        String detalhes
) {
}