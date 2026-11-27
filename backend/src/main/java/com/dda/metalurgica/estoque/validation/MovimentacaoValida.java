package com.dda.metalurgica.estoque.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MovimentacaoValidaValidator.class)
@Documented
public @interface MovimentacaoValida {
    String message() default "Movimentação inválida para o tipo informado.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}