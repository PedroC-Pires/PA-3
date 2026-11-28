package com.dda.metalurgica.estoque.config;

import com.dda.metalurgica.estoque.domain.Usuario;
import com.dda.metalurgica.estoque.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class UsuarioStatusFilter extends OncePerRequestFilter {

    private final UsuarioRepository usuarioRepository;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;

    public UsuarioStatusFilter(UsuarioRepository usuarioRepository,
                               JwtAuthenticationEntryPoint authenticationEntryPoint) {
        this.usuarioRepository = usuarioRepository;
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filtro) throws ServletException, IOException {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacao == null || !(autenticacao.getPrincipal() instanceof Jwt jwt)) {
            filtro.doFilter(request, response);
            return;
        }

        Optional<Usuario> usuario = buscarUsuario(jwt);
        if (usuario.isEmpty() || !usuario.get().isAtivo() || perfilAlterado(jwt, usuario.get())) {
            SecurityContextHolder.clearContext();
            authenticationEntryPoint.commence(request, response,
                    new BadCredentialsException("Token inválido para o usuário autenticado."));
            return;
        }

        filtro.doFilter(request, response);
    }

    private Optional<Usuario> buscarUsuario(Jwt jwt) {
        try {
            return usuarioRepository.findById(Long.valueOf(jwt.getSubject()));
        } catch (NumberFormatException ex) {
            return Optional.empty();
        }
    }

    private boolean perfilAlterado(Jwt jwt, Usuario usuario) {
        String perfil = jwt.getClaimAsString("perfil");
        return perfil != null && !perfil.equals(usuario.getPerfil().name());
    }
}
