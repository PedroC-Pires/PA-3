package com.dda.metalurgica.estoque.validation;

import com.dda.metalurgica.estoque.domain.TipoMovimentacao;
import com.dda.metalurgica.estoque.dto.MovimentacaoRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class MovimentacaoValidaValidator
        implements ConstraintValidator<MovimentacaoValida, MovimentacaoRequest> {

    @Override
    public boolean isValid(MovimentacaoRequest value, ConstraintValidatorContext context) {
        if (value == null || value.tipo() == null) {
            return true;
        }

        if (value.tipo() == TipoMovimentacao.AJUSTE) {
            return value.motivoAjuste() != null
                    && value.sentido() != null
                    && value.motivo() != null
                    && !value.motivo().isBlank();
        }

        return value.motivoAjuste() == null && value.sentido() == null;
    }
}