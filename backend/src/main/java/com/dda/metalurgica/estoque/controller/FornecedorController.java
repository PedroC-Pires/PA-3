package com.dda.metalurgica.estoque.controller;

import com.dda.metalurgica.estoque.dto.FornecedorRequest;
import com.dda.metalurgica.estoque.dto.FornecedorResponse;
import com.dda.metalurgica.estoque.service.CurrentUserService;
import com.dda.metalurgica.estoque.service.FornecedorService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fornecedores")
public class FornecedorController {

    private final FornecedorService fornecedorService;
    private final CurrentUserService currentUserService;

    public FornecedorController(FornecedorService fornecedorService,
                                CurrentUserService currentUserService) {
        this.fornecedorService = fornecedorService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<FornecedorResponse> listar() {
        return fornecedorService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FornecedorResponse criar(@Valid @RequestBody FornecedorRequest request,
                                    Authentication authentication) {
        return fornecedorService.criar(request, currentUserService.atual(authentication));
    }

    @DeleteMapping("/{fornecedorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long fornecedorId, Authentication authentication) {
        fornecedorService.excluir(fornecedorId, currentUserService.atual(authentication));
    }
}