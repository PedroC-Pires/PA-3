package com.dda.metalurgica.estoque.controller;

import com.dda.metalurgica.estoque.service.AlertaService;
import com.dda.metalurgica.estoque.util.PaginacaoUtil;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/alertas")
public class AlertaController {

    private final AlertaService alertaService;

    public AlertaController(AlertaService alertaService) {
        this.alertaService = alertaService;
    }

    @GetMapping
    public Object listar(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String direcao) {
        if (!PaginacaoUtil.requisitada(page, size, sort, direcao)) {
            return alertaService.listar();
        }
        Pageable paginacao = PaginacaoUtil.pageable(page, size, sort, direcao,
                PaginacaoUtil.CAMPOS_ALERTA, PaginacaoUtil.ORDEM_ALERTA);
        return alertaService.listarPaginado(paginacao);
    }
}