package com.dda.metalurgica.estoque.exception;

import com.dda.metalurgica.estoque.dto.ErroResponse;
import com.dda.metalurgica.estoque.dto.ValidacaoCampo;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException ex) {
        List<ValidacaoCampo> campos = ex.getBindingResult().getAllErrors().stream()
                .map(erro -> {
                    String campo = erro instanceof FieldError fieldError
                            ? fieldError.getField()
                            : erro.getObjectName();
                    return new ValidacaoCampo(campo, erro.getDefaultMessage());
                })
                .toList();
        return responder(HttpStatus.BAD_REQUEST, "RequisicaoInvalida", "Dados informados são inválidos.", campos);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErroResponse> violacao(ConstraintViolationException ex) {
        List<ValidacaoCampo> campos = ex.getConstraintViolations().stream()
                .map(v -> new ValidacaoCampo(ultimoNo(v.getPropertyPath()), v.getMessage()))
                .toList();
        return responder(HttpStatus.BAD_REQUEST, "RequisicaoInvalida", "Parâmetros inválidos.", campos);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> corpoInvalido(HttpMessageNotReadableException ex) {
        return responder(HttpStatus.BAD_REQUEST, "RequisicaoInvalida", "Corpo da requisição inválido.", List.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tipoInvalido(MethodArgumentTypeMismatchException ex) {
        return responder(HttpStatus.BAD_REQUEST, "RequisicaoInvalida",
                "Parâmetro inválido: " + ex.getName() + ".", List.of());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroResponse> parametroAusente(MissingServletRequestParameterException ex) {
        return responder(HttpStatus.BAD_REQUEST, "RequisicaoInvalida",
                "Parâmetro obrigatório ausente: " + ex.getParameterName() + ".", List.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResponse> recursoNaoMapeado(NoResourceFoundException ex) {
        return responder(HttpStatus.NOT_FOUND, "NaoEncontrado", "Recurso não encontrado.", List.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResponse> metodoNaoPermitido(HttpRequestMethodNotSupportedException ex) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED, "MetodoNaoPermitido",
                "Método HTTP não permitido para este recurso.", List.of());
    }

    @ExceptionHandler(RequisicaoInvalidaException.class)
    public ResponseEntity<ErroResponse> requisicaoInvalida(RequisicaoInvalidaException ex) {
        return responder(HttpStatus.BAD_REQUEST, "RequisicaoInvalida", ex.getMessage(), ex.getValidacoes());
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> naoEncontrado(RecursoNaoEncontradoException ex) {
        return responder(HttpStatus.NOT_FOUND, "NaoEncontrado", ex.getMessage(), List.of());
    }

    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ErroResponse> conflito(ConflitoException ex) {
        return responder(HttpStatus.CONFLICT, "Conflito", ex.getMessage(), List.of());
    }

    @ExceptionHandler(SaldoInsuficienteException.class)
    public ResponseEntity<ErroResponse> saldoInsuficiente(SaldoInsuficienteException ex) {
        return responder(HttpStatus.UNPROCESSABLE_ENTITY, "SaldoInsuficiente", ex.getMessage(), List.of());
    }

    @ExceptionHandler(LimiteExcedidoException.class)
    public ResponseEntity<ErroResponse> limiteExcedido(LimiteExcedidoException ex) {
        return responder(HttpStatus.TOO_MANY_REQUESTS, "LimiteExcedido", ex.getMessage(), List.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroResponse> acessoNegado(AccessDeniedException ex) {
        return responder(HttpStatus.FORBIDDEN, "AcessoNegado", "Você não tem permissão para esta operação.", List.of());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErroResponse> naoAutorizado(AuthenticationException ex) {
        return responder(HttpStatus.UNAUTHORIZED, "NaoAutorizado", "Credenciais inválidas.", List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> inesperado(Exception ex) {
        log.error("Erro não tratado na API", ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "ErroInterno",
                "Erro interno. Tente novamente mais tarde.", List.of());
    }

    private String ultimoNo(Path caminho) {
        String nome = caminho.toString();
        int indice = nome.lastIndexOf('.');
        return indice >= 0 ? nome.substring(indice + 1) : nome;
    }

    private ResponseEntity<ErroResponse> responder(HttpStatus status, String erro,
                                                   String mensagem, List<ValidacaoCampo> validacoes) {
        return ResponseEntity.status(status).body(new ErroResponse(
                Instant.now(), status.value(), erro, mensagem, validacoes));
    }
}