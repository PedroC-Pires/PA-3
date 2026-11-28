package com.dda.metalurgica.estoque.service;

import com.dda.metalurgica.estoque.domain.AcaoAuditoria;
import com.dda.metalurgica.estoque.domain.Fornecedor;
import com.dda.metalurgica.estoque.domain.Usuario;
import com.dda.metalurgica.estoque.dto.FornecedorRequest;
import com.dda.metalurgica.estoque.dto.FornecedorResponse;
import com.dda.metalurgica.estoque.dto.PaginacaoResponse;
import com.dda.metalurgica.estoque.exception.ConflitoException;
import com.dda.metalurgica.estoque.exception.RecursoNaoEncontradoException;
import com.dda.metalurgica.estoque.repository.FornecedorRepository;
import com.dda.metalurgica.estoque.repository.MovimentacaoRepository;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FornecedorService {

    private final FornecedorRepository fornecedorRepository;
    private final MovimentacaoRepository movimentacaoRepository;
    private final AuditoriaService auditoriaService;

    public FornecedorService(FornecedorRepository fornecedorRepository,
                             MovimentacaoRepository movimentacaoRepository,
                             AuditoriaService auditoriaService) {
        this.fornecedorRepository = fornecedorRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<FornecedorResponse> listar() {
        return fornecedorRepository.findAll().stream().map(this::responder).toList();
    }

    @Transactional(readOnly = true)
    public PaginacaoResponse<FornecedorResponse> listarPaginado(Pageable paginacao) {
        return PaginacaoResponse.de(fornecedorRepository.findAll(paginacao).map(this::responder));
    }

    @Transactional(readOnly = true)
    public Fornecedor buscarEntidade(Long id) {
        return fornecedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor não encontrado."));
    }

    @Transactional
    public FornecedorResponse criar(FornecedorRequest request, Usuario usuarioAtual) {
        validarDuplicidade(request.nome(), request.cnpj());

        Fornecedor fornecedor = new Fornecedor(
                request.nome().trim(),
                normalizar(request.cnpj()),
                request.email(),
                request.telefone(),
                request.endereco(),
                request.ativo() == null || request.ativo());
        fornecedorRepository.save(fornecedor);
        auditoriaService.registrar(usuarioAtual, AcaoAuditoria.CRIAR, "FORNECEDOR",
                "Fornecedor " + fornecedor.getNome() + " criado.");
        return responder(fornecedor);
    }

    @Transactional
    public void excluir(Long id, Usuario usuarioAtual) {
        Fornecedor fornecedor = fornecedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor não encontrado."));
        if (movimentacaoRepository.existsByFornecedorId(id)) {
            throw new ConflitoException("Fornecedor possui movimentações vinculadas.");
        }
        fornecedorRepository.delete(fornecedor);
        auditoriaService.registrar(usuarioAtual, AcaoAuditoria.EXCLUIR, "FORNECEDOR",
                "Fornecedor " + fornecedor.getNome() + " excluído.");
    }

    private void validarDuplicidade(String nome, String cnpj) {
        String cnpjNormalizado = normalizar(cnpj);
        if (fornecedorRepository.existsByNomeIgnoreCase(nome.trim())
                || (cnpjNormalizado != null && fornecedorRepository.existsByCnpj(cnpjNormalizado))) {
            throw new ConflitoException("Já existe fornecedor com este nome ou CNPJ.");
        }
    }

    private String normalizar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private FornecedorResponse responder(Fornecedor fornecedor) {
        return new FornecedorResponse(
                fornecedor.getId(),
                fornecedor.getNome(),
                fornecedor.getCnpj(),
                fornecedor.getEmail(),
                fornecedor.getTelefone(),
                fornecedor.getEndereco(),
                fornecedor.isAtivo());
    }
}