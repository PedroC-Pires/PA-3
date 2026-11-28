package com.dda.metalurgica.estoque.service;

import com.dda.metalurgica.estoque.domain.AcaoAuditoria;
import com.dda.metalurgica.estoque.domain.Fabricante;
import com.dda.metalurgica.estoque.domain.Usuario;
import com.dda.metalurgica.estoque.dto.FabricanteRequest;
import com.dda.metalurgica.estoque.dto.FabricanteResponse;
import com.dda.metalurgica.estoque.dto.PaginacaoResponse;
import com.dda.metalurgica.estoque.exception.ConflitoException;
import com.dda.metalurgica.estoque.exception.RecursoNaoEncontradoException;
import com.dda.metalurgica.estoque.repository.FabricanteRepository;
import com.dda.metalurgica.estoque.repository.PastilhaRepository;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FabricanteService {

    private final FabricanteRepository fabricanteRepository;
    private final PastilhaRepository pastilhaRepository;
    private final AuditoriaService auditoriaService;

    public FabricanteService(FabricanteRepository fabricanteRepository,
                             PastilhaRepository pastilhaRepository,
                             AuditoriaService auditoriaService) {
        this.fabricanteRepository = fabricanteRepository;
        this.pastilhaRepository = pastilhaRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<FabricanteResponse> listar() {
        return fabricanteRepository.findAll().stream().map(this::responder).toList();
    }

    @Transactional(readOnly = true)
    public PaginacaoResponse<FabricanteResponse> listarPaginado(Pageable paginacao) {
        return PaginacaoResponse.de(fabricanteRepository.findAll(paginacao).map(this::responder));
    }

    @Transactional
    public FabricanteResponse criar(FabricanteRequest request, Usuario usuarioAtual) {
        validarDuplicidade(request.nome(), request.cnpj(), null);

        Fabricante fabricante = new Fabricante(
                request.nome().trim(),
                normalizar(request.cnpj()),
                request.email(),
                request.telefone(),
                request.ativo() == null || request.ativo());
        fabricanteRepository.save(fabricante);
        auditoriaService.registrar(usuarioAtual, AcaoAuditoria.CRIAR, "FABRICANTE",
                "Fabricante " + fabricante.getNome() + " criado.");
        return responder(fabricante);
    }

    @Transactional
    public FabricanteResponse atualizar(Long id, FabricanteRequest request, Usuario usuarioAtual) {
        Fabricante fabricante = fabricanteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fabricante não encontrado."));
        validarDuplicidade(request.nome(), request.cnpj(), id);

        fabricante.setNome(request.nome().trim());
        fabricante.setCnpj(normalizar(request.cnpj()));
        fabricante.setEmail(request.email());
        fabricante.setTelefone(request.telefone());
        fabricante.setAtivo(request.ativo() == null || request.ativo());
        auditoriaService.registrar(usuarioAtual, AcaoAuditoria.ALTERAR, "FABRICANTE",
                "Fabricante " + fabricante.getNome() + " atualizado.");
        return responder(fabricante);
    }

    @Transactional
    public void excluir(Long id, Usuario usuarioAtual) {
        Fabricante fabricante = fabricanteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fabricante não encontrado."));
        if (pastilhaRepository.existsByFabricanteId(id)) {
            throw new ConflitoException("Fabricante possui pastilhas vinculadas.");
        }
        fabricanteRepository.delete(fabricante);
        auditoriaService.registrar(usuarioAtual, AcaoAuditoria.EXCLUIR, "FABRICANTE",
                "Fabricante " + fabricante.getNome() + " excluído.");
    }

    private void validarDuplicidade(String nome, String cnpj, Long id) {
        String cnpjNormalizado = normalizar(cnpj);
        boolean nomeDuplicado = id == null
                ? fabricanteRepository.existsByNomeIgnoreCase(nome.trim())
                : fabricanteRepository.existsByNomeIgnoreCaseAndIdNot(nome.trim(), id);
        boolean cnpjDuplicado = cnpjNormalizado != null
                && (id == null
                    ? fabricanteRepository.existsByCnpj(cnpjNormalizado)
                    : fabricanteRepository.existsByCnpjAndIdNot(cnpjNormalizado, id));
        if (nomeDuplicado || cnpjDuplicado) {
            throw new ConflitoException("Já existe fabricante com este nome ou CNPJ.");
        }
    }

    private String normalizar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private FabricanteResponse responder(Fabricante fabricante) {
        return new FabricanteResponse(
                fabricante.getId(),
                fabricante.getNome(),
                fabricante.getCnpj(),
                fabricante.getEmail(),
                fabricante.getTelefone(),
                fabricante.isAtivo());
    }
}