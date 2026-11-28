package com.dda.metalurgica.estoque.controller;

import com.dda.metalurgica.estoque.service.RelatorioService;
import com.dda.metalurgica.estoque.util.PaginacaoUtil;
import java.time.LocalDate;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/relatorios")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/consumo")
    public Object consumo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String direcao) {
        if (!PaginacaoUtil.requisitada(page, size, sort, direcao)) {
            return relatorioService.consumo(dataInicio, dataFim);
        }
        Pageable paginacao = PaginacaoUtil.pageable(page, size, sort, direcao,
                PaginacaoUtil.CAMPOS_RELATORIO_CONSUMO,
                PaginacaoUtil.ORDEM_RELATORIO_CONSUMO);
        return relatorioService.consumoPaginado(dataInicio, dataFim, paginacao);
    }

    @GetMapping("/reposicao")
    public Object reposicao(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String direcao) {
        if (!PaginacaoUtil.requisitada(page, size, sort, direcao)) {
            return relatorioService.reposicao();
        }
        Pageable paginacao = PaginacaoUtil.pageable(page, size, sort, direcao,
                PaginacaoUtil.CAMPOS_RELATORIO_REPOSICAO,
                PaginacaoUtil.ORDEM_RELATORIO_REPOSICAO);
        return relatorioService.reposicaoPaginado(paginacao);
    }

    @GetMapping("/movimentacoes")
    public Object movimentacoes(
            @RequestParam(required = false) Long pastilhaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String direcao) {
        if (!PaginacaoUtil.requisitada(page, size, sort, direcao)) {
            return relatorioService.movimentacoes(pastilhaId, dataInicio, dataFim);
        }
        Pageable paginacao = PaginacaoUtil.pageable(page, size, sort, direcao,
                PaginacaoUtil.CAMPOS_MOVIMENTACAO, PaginacaoUtil.ORDEM_MOVIMENTACAO);
        return relatorioService.movimentacoesPaginado(
                pastilhaId, dataInicio, dataFim, paginacao);
    }
}