package com.dda.metalurgica.estoque.controller;

import com.dda.metalurgica.estoque.dto.FabricanteRequest;
import com.dda.metalurgica.estoque.dto.FabricanteResponse;
import com.dda.metalurgica.estoque.service.CurrentUserService;
import com.dda.metalurgica.estoque.service.FabricanteService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fabricantes")
public class FabricanteController {

    private final FabricanteService fabricanteService;
    private final CurrentUserService currentUserService;

    public FabricanteController(FabricanteService fabricanteService,
                                CurrentUserService currentUserService) {
        this.fabricanteService = fabricanteService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<FabricanteResponse> listar() {
        return fabricanteService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FabricanteResponse criar(@Valid @RequestBody FabricanteRequest request,
                                    Authentication authentication) {
        return fabricanteService.criar(request, currentUserService.atual(authentication));
    }

    @PutMapping("/{fabricanteId}")
    public FabricanteResponse atualizar(@PathVariable Long fabricanteId,
                                        @Valid @RequestBody FabricanteRequest request,
                                        Authentication authentication) {
        return fabricanteService.atualizar(fabricanteId, request,
                currentUserService.atual(authentication));
    }

    @DeleteMapping("/{fabricanteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long fabricanteId, Authentication authentication) {
        fabricanteService.excluir(fabricanteId, currentUserService.atual(authentication));
    }
}