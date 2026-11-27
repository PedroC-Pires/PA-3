package com.dda.metalurgica.estoque.controller;

import com.dda.metalurgica.estoque.dto.AlertaEstoque;
import com.dda.metalurgica.estoque.service.AlertaService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/alertas")
public class AlertaController {

    private final AlertaService alertaService;

    public AlertaController(AlertaService alertaService) {
        this.alertaService = alertaService;
    }

    @GetMapping
    public List<AlertaEstoque> listar() {
        return alertaService.listar();
    }
}