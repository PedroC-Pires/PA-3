package com.dda.metalurgica.estoque.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CnpjValidoValidator implements ConstraintValidator<CnpjValido, String> {

    private static final int[] PESOS_PRIMEIRO = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_SEGUNDO = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext contexto) {
        if (valor == null || valor.isBlank()) {
            return true;
        }
        String digitos = valor.replaceAll("\\D", "");
        if (digitos.length() != 14 || digitos.chars().allMatch(c -> c == digitos.charAt(0))) {
            return false;
        }
        return calcularDigito(digitos, PESOS_PRIMEIRO, 12) == Character.getNumericValue(digitos.charAt(12))
                && calcularDigito(digitos, PESOS_SEGUNDO, 13) == Character.getNumericValue(digitos.charAt(13));
    }

    private int calcularDigito(String digitos, int[] pesos, int quantidade) {
        int soma = 0;
        for (int i = 0; i < quantidade; i++) {
            soma += Character.getNumericValue(digitos.charAt(i)) * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
