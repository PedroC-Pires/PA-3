package com.dda.metalurgica.estoque.exception;

import com.dda.metalurgica.estoque.dto.ValidacaoCampo;
import java.util.List;

public class RequisicaoInvalidaException extends RuntimeException {
    private final List<ValidacaoCampo> validacoes;

    public RequisicaoInvalidaException(String mensagem) {
        this(mensagem, List.of());
    }

    public RequisicaoInvalidaException(String mensagem, List<ValidacaoCampo> validacoes) {
        super(mensagem);
        this.validacoes = validacoes;
    }

    public List<ValidacaoCampo> getValidacoes() {
        return validacoes;
    }
}