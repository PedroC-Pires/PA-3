package com.dda.metalurgica.estoque.service;

import com.dda.metalurgica.estoque.domain.AcaoAuditoria;
import com.dda.metalurgica.estoque.domain.Fabricante;
import com.dda.metalurgica.estoque.domain.Pastilha;
import com.dda.metalurgica.estoque.domain.SituacaoSaldo;
import com.dda.metalurgica.estoque.domain.Usuario;
import com.dda.metalurgica.estoque.dto.EstoqueMinimoRequest;
import com.dda.metalurgica.estoque.dto.PaginacaoResponse;
import com.dda.metalurgica.estoque.dto.PastilhaRequest;
import com.dda.metalurgica.estoque.dto.PastilhaResponse;
import com.dda.metalurgica.estoque.dto.SaldoPastilha;
import com.dda.metalurgica.estoque.exception.ConflitoException;
import com.dda.metalurgica.estoque.exception.RecursoNaoEncontradoException;
import com.dda.metalurgica.estoque.repository.FabricanteRepository;
import com.dda.metalurgica.estoque.repository.PastilhaRepository;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PastilhaService {

    private final PastilhaRepository pastilhaRepository;
    private final FabricanteRepository fabricanteRepository;
    private final AuditoriaService auditoriaService;

    public PastilhaService(PastilhaRepository pastilhaRepository,
                           FabricanteRepository fabricanteRepository,
                           AuditoriaService auditoriaService) {
        this.pastilhaRepository = pastilhaRepository;
        this.fabricanteRepository = fabricanteRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<PastilhaResponse> listar(String codigo, Long fabricanteId, boolean abaixoDoMinimo) {
        return listar(codigo, fabricanteId, abaixoDoMinimo, null);
    }

    @Transactional(readOnly = true)
    public List<PastilhaResponse> listar(String codigo, Long fabricanteId, boolean abaixoDoMinimo,
                                         Boolean ativo) {
        return pastilhaRepository.filtrar(filtroCodigo(codigo), fabricanteId, abaixoDoMinimo, ativo)
                .stream()
                .map(this::responder)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaginacaoResponse<PastilhaResponse> listarPaginado(
            String codigo, Long fabricanteId, boolean abaixoDoMinimo, Boolean ativo,
            Pageable paginacao) {
        return PaginacaoResponse.de(pastilhaRepository.filtrarPaginado(
                filtroCodigo(codigo), fabricanteId, abaixoDoMinimo, ativo, paginacao)
                .map(this::responder));
    }

    private String filtroCodigo(String codigo) {
        return codigo == null || codigo.isBlank() ? null : "%" + codigo.trim() + "%";
    }

    @Transactional(readOnly = true)
    public PastilhaResponse buscar(Long id) {
        return responder(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public Pastilha buscarEntidade(Long id) {
        return pastilhaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pastilha não encontrada."));
    }

    @Transactional(readOnly = true)
    public SaldoPastilha saldo(Long id) {
        Pastilha pastilha = buscarEntidade(id);
        SituacaoSaldo situacao = pastilha.getSaldoAtual() == 0
                ? SituacaoSaldo.ZERADO
                : pastilha.getSaldoAtual() <= pastilha.getEstoqueMinimo()
                    ? SituacaoSaldo.ABAIXO_DO_MINIMO
                    : SituacaoSaldo.OK;
        return new SaldoPastilha(
                pastilha.getId(),
                pastilha.getCodigo(),
                pastilha.getDescricao(),
                pastilha.getSaldoAtual(),
                situacao);
    }

    @Transactional
    public PastilhaResponse criar(PastilhaRequest request, Usuario usuarioAtual) {
        Fabricante fabricante = buscarFabricante(request.fabricanteId());
        String codigo = request.codigo().trim();
        if (pastilhaRepository.existsByCodigo(codigo)) {
            throw new ConflitoException("Já existe pastilha com este código.");
        }

        Pastilha pastilha = new Pastilha(
                codigo,
                request.descricao().trim(),
                fabricante,
                request.aplicacao(),
                request.estoqueMinimo(),
                request.ativo() == null || request.ativo());
        pastilhaRepository.save(pastilha);
        auditoriaService.registrar(usuarioAtual, AcaoAuditoria.CRIAR, "PASTILHA",
                "Pastilha " + pastilha.getCodigo() + " criada.");
        return responder(pastilha);
    }

    @Transactional
    public PastilhaResponse atualizar(Long id, PastilhaRequest request, Usuario usuarioAtual) {
        Pastilha pastilha = buscarEntidade(id);
        Fabricante fabricante = buscarFabricante(request.fabricanteId());
        String codigo = request.codigo().trim();
        if (pastilhaRepository.existsByCodigoAndIdNot(codigo, id)) {
            throw new ConflitoException("Já existe pastilha com este código.");
        }

        pastilha.setCodigo(codigo);
        pastilha.setDescricao(request.descricao().trim());
        pastilha.setFabricante(fabricante);
        pastilha.setAplicacao(request.aplicacao());
        pastilha.setEstoqueMinimo(request.estoqueMinimo());
        pastilha.setAtivo(request.ativo() == null || request.ativo());
        auditoriaService.registrar(usuarioAtual, AcaoAuditoria.ALTERAR, "PASTILHA",
                "Pastilha " + pastilha.getCodigo() + " atualizada.");
        return responder(pastilha);
    }

    @Transactional
    public PastilhaResponse alterarEstoqueMinimo(Long id, EstoqueMinimoRequest request,
                                                 Usuario usuarioAtual) {
        Pastilha pastilha = buscarEntidade(id);
        pastilha.setEstoqueMinimo(request.estoqueMinimo());
        auditoriaService.registrar(usuarioAtual, AcaoAuditoria.ALTERAR, "PASTILHA",
                "Estoque mínimo da pastilha " + pastilha.getCodigo() + " alterado para "
                        + request.estoqueMinimo() + ".");
        return responder(pastilha);
    }

    @Transactional
    public void excluir(Long id, Usuario usuarioAtual) {
        Pastilha pastilha = buscarEntidade(id);
        pastilha.setAtivo(false);
        auditoriaService.registrar(usuarioAtual, AcaoAuditoria.EXCLUIR, "PASTILHA",
                "Pastilha " + pastilha.getCodigo() + " inativada.");
    }

    private Fabricante buscarFabricante(Long id) {
        return fabricanteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fabricante não encontrado."));
    }

    private PastilhaResponse responder(Pastilha pastilha) {
        return new PastilhaResponse(
                pastilha.getId(),
                pastilha.getCodigo(),
                pastilha.getDescricao(),
                pastilha.getFabricante().getId(),
                pastilha.getAplicacao(),
                pastilha.getEstoqueMinimo(),
                pastilha.getSaldoAtual(),
                pastilha.isAtivo());
    }
}