package com.dda.metalurgica.estoque.controller;

import com.dda.metalurgica.estoque.dto.EstoqueMinimoRequest;
import com.dda.metalurgica.estoque.dto.PastilhaRequest;
import com.dda.metalurgica.estoque.dto.PastilhaResponse;
import com.dda.metalurgica.estoque.dto.SaldoPastilha;
import com.dda.metalurgica.estoque.service.CurrentUserService;
import com.dda.metalurgica.estoque.service.PastilhaService;
import com.dda.metalurgica.estoque.util.PaginacaoUtil;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pastilhas")
public class PastilhaController {

    private final PastilhaService pastilhaService;
    private final CurrentUserService currentUserService;

    public PastilhaController(PastilhaService pastilhaService,
                              CurrentUserService currentUserService) {
        this.pastilhaService = pastilhaService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public Object listar(
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) Long fabricanteId,
            @RequestParam(required = false, defaultValue = "false") boolean abaixoDoMinimo,
            @RequestParam(required = false) Boolean ativo,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String direcao) {
        if (!PaginacaoUtil.requisitada(page, size, sort, direcao)) {
            return pastilhaService.listar(codigo, fabricanteId, abaixoDoMinimo, ativo);
        }
        Pageable paginacao = PaginacaoUtil.pageable(page, size, sort, direcao,
                PaginacaoUtil.CAMPOS_PASTILHA, PaginacaoUtil.ORDEM_PASTILHA);
        return pastilhaService.listarPaginado(
                codigo, fabricanteId, abaixoDoMinimo, ativo, paginacao);
    }

    @GetMapping("/{pastilhaId}")
    public PastilhaResponse buscar(@PathVariable Long pastilhaId) {
        return pastilhaService.buscar(pastilhaId);
    }

    @GetMapping("/{pastilhaId}/saldo")
    public SaldoPastilha saldo(@PathVariable Long pastilhaId) {
        return pastilhaService.saldo(pastilhaId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PastilhaResponse criar(@Valid @RequestBody PastilhaRequest request,
                                  Authentication authentication) {
        return pastilhaService.criar(request, currentUserService.atual(authentication));
    }

    @PutMapping("/{pastilhaId}")
    public PastilhaResponse atualizar(@PathVariable Long pastilhaId,
                                      @Valid @RequestBody PastilhaRequest request,
                                      Authentication authentication) {
        return pastilhaService.atualizar(pastilhaId, request,
                currentUserService.atual(authentication));
    }

    @PatchMapping("/{pastilhaId}/estoque-minimo")
    public PastilhaResponse alterarEstoqueMinimo(@PathVariable Long pastilhaId,
                                                 @Valid @RequestBody EstoqueMinimoRequest request,
                                                 Authentication authentication) {
        return pastilhaService.alterarEstoqueMinimo(pastilhaId, request,
                currentUserService.atual(authentication));
    }

    @DeleteMapping("/{pastilhaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long pastilhaId, Authentication authentication) {
        pastilhaService.excluir(pastilhaId, currentUserService.atual(authentication));
    }
}