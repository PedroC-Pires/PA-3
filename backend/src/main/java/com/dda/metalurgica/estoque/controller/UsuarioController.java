package com.dda.metalurgica.estoque.controller;

import com.dda.metalurgica.estoque.dto.UsuarioRequest;
import com.dda.metalurgica.estoque.dto.UsuarioResponse;
import com.dda.metalurgica.estoque.service.CurrentUserService;
import com.dda.metalurgica.estoque.service.UsuarioService;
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
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final CurrentUserService currentUserService;

    public UsuarioController(UsuarioService usuarioService, CurrentUserService currentUserService) {
        this.usuarioService = usuarioService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse criar(@Valid @RequestBody UsuarioRequest request,
                                 Authentication authentication) {
        return usuarioService.criar(request, currentUserService.atual(authentication));
    }

    @DeleteMapping("/{usuarioId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long usuarioId, Authentication authentication) {
        usuarioService.excluir(usuarioId, currentUserService.atual(authentication));
    }
}