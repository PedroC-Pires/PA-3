package com.dda.metalurgica.estoque.controller;

import com.dda.metalurgica.estoque.domain.TipoMovimentacao;
import com.dda.metalurgica.estoque.dto.MovimentacaoRequest;
import com.dda.metalurgica.estoque.dto.MovimentacaoResponse;
import com.dda.metalurgica.estoque.service.CurrentUserService;
import com.dda.metalurgica.estoque.service.MovimentacaoService;
import com.dda.metalurgica.estoque.util.PaginacaoUtil;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/movimentacoes")
public class MovimentacaoController {

    private final MovimentacaoService movimentacaoService;
    private final CurrentUserService currentUserService;

    public MovimentacaoController(MovimentacaoService movimentacaoService,
                                  CurrentUserService currentUserService) {
        this.movimentacaoService = movimentacaoService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public Object listar(
            @RequestParam(required = false) Long pastilhaId,
            @RequestParam(required = false) TipoMovimentacao tipo,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String direcao) {
        if (!PaginacaoUtil.requisitada(page, size, sort, direcao)) {
            return movimentacaoService.listar(pastilhaId, tipo, dataInicio, dataFim);
        }
        Pageable paginacao = PaginacaoUtil.pageable(page, size, sort, direcao,
                PaginacaoUtil.CAMPOS_MOVIMENTACAO, PaginacaoUtil.ORDEM_MOVIMENTACAO);
        return movimentacaoService.listarPaginado(
                pastilhaId, tipo, dataInicio, dataFim, paginacao);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovimentacaoResponse registrar(@Valid @RequestBody MovimentacaoRequest request,
                                          Authentication authentication) {
        return movimentacaoService.registrar(
                request,
                currentUserService.atual(authentication),
                currentUserService.isGerente(authentication));
    }
}