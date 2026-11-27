package com.dda.metalurgica.estoque.controller;

import com.dda.metalurgica.estoque.dto.MovimentacaoResponse;
import com.dda.metalurgica.estoque.dto.RelatorioConsumo;
import com.dda.metalurgica.estoque.dto.RelatorioReposicao;
import com.dda.metalurgica.estoque.service.RelatorioService;
import java.time.LocalDate;
import java.util.List;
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
    public List<RelatorioConsumo> consumo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        return relatorioService.consumo(dataInicio, dataFim);
    }

    @GetMapping("/reposicao")
    public List<RelatorioReposicao> reposicao() {
        return relatorioService.reposicao();
    }

    @GetMapping("/movimentacoes")
    public List<MovimentacaoResponse> movimentacoes(
            @RequestParam(required = false) Long pastilhaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        return relatorioService.movimentacoes(pastilhaId, dataInicio, dataFim);
    }
}