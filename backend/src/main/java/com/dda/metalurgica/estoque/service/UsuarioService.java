package com.dda.metalurgica.estoque.service;

import com.dda.metalurgica.estoque.domain.AcaoAuditoria;
import com.dda.metalurgica.estoque.domain.Perfil;
import com.dda.metalurgica.estoque.domain.Usuario;
import com.dda.metalurgica.estoque.dto.PaginacaoResponse;
import com.dda.metalurgica.estoque.dto.UsuarioRequest;
import com.dda.metalurgica.estoque.dto.UsuarioResponse;
import com.dda.metalurgica.estoque.exception.ConflitoException;
import com.dda.metalurgica.estoque.exception.RecursoNaoEncontradoException;
import com.dda.metalurgica.estoque.repository.UsuarioRepository;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoriaService;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                          AuditoriaService auditoriaService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(this::responder).toList();
    }

    @Transactional(readOnly = true)
    public PaginacaoResponse<UsuarioResponse> listarPaginado(Pageable paginacao) {
        return PaginacaoResponse.de(usuarioRepository.findAll(paginacao).map(this::responder));
    }

    @Transactional
    public UsuarioResponse criar(UsuarioRequest request, Usuario usuarioAtual) {
        String email = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflitoException("Já existe usuário com este e-mail.");
        }

        Usuario usuario = new Usuario(
                request.nome().trim(),
                email,
                passwordEncoder.encode(request.senha()),
                request.perfil(),
                request.ativo() == null || request.ativo());
        usuarioRepository.save(usuario);
        auditoriaService.registrar(usuarioAtual, AcaoAuditoria.CRIAR, "USUARIO",
                "Usuário " + usuario.getEmail() + " criado com perfil " + usuario.getPerfil() + ".");
        return responder(usuario);
    }

    @Transactional
    public void excluir(Long id, Usuario usuarioAtual) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

        if (id.equals(usuarioAtual.getId())) {
            throw new ConflitoException("Não é possível excluir o usuário autenticado.");
        }
        if (usuario.getPerfil() == Perfil.GERENTE && usuario.isAtivo()
                && usuarioRepository.findAll().stream()
                        .filter(u -> u.getPerfil() == Perfil.GERENTE && u.isAtivo()).count() <= 1) {
            throw new ConflitoException("Não é possível excluir o último gerente ativo.");
        }

        usuario.setAtivo(false);
        auditoriaService.registrar(usuarioAtual, AcaoAuditoria.EXCLUIR, "USUARIO",
                "Usuário " + usuario.getEmail() + " inativado.");
    }

    private UsuarioResponse responder(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil(),
                usuario.isAtivo());
    }
}