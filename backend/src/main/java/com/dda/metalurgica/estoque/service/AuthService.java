package com.dda.metalurgica.estoque.service;

import com.dda.metalurgica.estoque.config.JwtService;
import com.dda.metalurgica.estoque.domain.Usuario;
import com.dda.metalurgica.estoque.dto.LoginRequest;
import com.dda.metalurgica.estoque.dto.LoginResponse;
import com.dda.metalurgica.estoque.dto.UsuarioResponse;
import com.dda.metalurgica.estoque.repository.UsuarioRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LoginRateLimiter rateLimiter;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, LoginRateLimiter rateLimiter) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.rateLimiter = rateLimiter;
    }

    public LoginResponse login(LoginRequest request, String ip) {
        rateLimiter.verificar(request.email(), ip);

        Usuario usuario = usuarioRepository.findByEmail(request.email().trim().toLowerCase())
                .orElse(null);

        if (usuario == null || !usuario.isAtivo()
                || !passwordEncoder.matches(request.senha(), usuario.getSenhaHash())) {
            rateLimiter.registrarFalha(request.email(), ip);
            throw new BadCredentialsException("E-mail ou senha inválidos.");
        }

        rateLimiter.limpar(request.email(), ip);
        return new LoginResponse(
                jwtService.gerarToken(usuario),
                "Bearer",
                jwtService.getExpirationSeconds(),
                new UsuarioResponse(
                        usuario.getId(),
                        usuario.getNome(),
                        usuario.getEmail(),
                        usuario.getPerfil(),
                        usuario.isAtivo()));
    }
}