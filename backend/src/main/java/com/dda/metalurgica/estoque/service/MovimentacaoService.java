package com.dda.metalurgica.estoque.service;

import com.dda.metalurgica.estoque.domain.AcaoAuditoria;
import com.dda.metalurgica.estoque.domain.Fornecedor;
import com.dda.metalurgica.estoque.domain.Movimentacao;
import com.dda.metalurgica.estoque.domain.Pastilha;
import com.dda.metalurgica.estoque.domain.SentidoAjuste;
import com.dda.metalurgica.estoque.domain.TipoMovimentacao;
import com.dda.metalurgica.estoque.domain.Usuario;
import com.dda.metalurgica.estoque.dto.MovimentacaoRequest;
import com.dda.metalurgica.estoque.dto.MovimentacaoResponse;
import com.dda.metalurgica.estoque.dto.PaginacaoResponse;
import com.dda.metalurgica.estoque.exception.RecursoNaoEncontradoException;
import com.dda.metalurgica.estoque.exception.RequisicaoInvalidaException;
import com.dda.metalurgica.estoque.exception.SaldoInsuficienteException;
import com.dda.metalurgica.estoque.repository.MovimentacaoRepository;
import com.dda.metalurgica.estoque.repository.PastilhaRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovimentacaoService {

    private final MovimentacaoRepository movimentacaoRepository;
    private final PastilhaRepository pastilhaRepository;
    private final FornecedorService fornecedorService;
    private final AuditoriaService auditoriaService;

    public MovimentacaoService(MovimentacaoRepository movimentacaoRepository,
                               PastilhaRepository pastilhaRepository,
                               FornecedorService fornecedorService,
                               AuditoriaService auditoriaService) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.pastilhaRepository = pastilhaRepository;
        this.fornecedorService = fornecedorService;
        this.auditoriaService = auditoriaService;
    }

    @Transactional
    public MovimentacaoResponse registrar(MovimentacaoRequest request, Usuario usuario,
                                          boolean gerente) {
        if (request.tipo() == TipoMovimentacao.AJUSTE && !gerente) {
            throw new AccessDeniedException("Ajustes de inventário são exclusivos do GERENTE.");
        }
        if (request.fornecedorId() != null && request.tipo() != TipoMovimentacao.ENTRADA) {
            throw new RequisicaoInvalidaException(
                    "Fornecedor só pode ser informado em movimentações de entrada.");
        }

        Pastilha pastilha = pastilhaRepository.findByIdForUpdate(request.pastilhaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pastilha não encontrada."));

        int quantidade = request.quantidade();
        int delta = calcularDelta(request, quantidade);
        if (delta < 0 && pastilha.getSaldoAtual() + delta < 0) {
            throw new SaldoInsuficienteException(
                    "Saldo insuficiente para a movimentação solicitada.");
        }

        Fornecedor fornecedor = request.fornecedorId() == null
                ? null
                : fornecedorService.buscarEntidade(request.fornecedorId());

        pastilha.ajustarSaldo(delta);
        Movimentacao movimentacao = new Movimentacao(
                pastilha,
                request.tipo(),
                quantidade,
                request.motivo(),
                request.motivoAjuste(),
                request.sentido(),
                fornecedor,
                pastilha.getSaldoAtual(),
                usuario);
        movimentacaoRepository.save(movimentacao);
        auditoriaService.registrar(usuario, AcaoAuditoria.CRIAR, "MOVIMENTACAO",
                request.tipo() + " de " + quantidade + " unidades da pastilha "
                        + pastilha.getCodigo() + ".");
        return mapear(movimentacao);
    }

    @Transactional(readOnly = true)
    public List<MovimentacaoResponse> listar(Long pastilhaId, TipoMovimentacao tipo,
                                             LocalDateTime dataInicio, LocalDateTime dataFim) {
        validarPeriodo(dataInicio, dataFim);
        return movimentacaoRepository.filtrar(pastilhaId, tipo, dataInicio, dataFim)
                .stream()
                .map(this::mapear)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaginacaoResponse<MovimentacaoResponse> listarPaginado(
            Long pastilhaId, TipoMovimentacao tipo, LocalDateTime dataInicio,
            LocalDateTime dataFim, Pageable paginacao) {
        validarPeriodo(dataInicio, dataFim);
        return PaginacaoResponse.de(movimentacaoRepository.filtrarPaginado(
                pastilhaId, tipo, dataInicio, dataFim, paginacao)
                .map(this::mapear));
    }

    private void validarPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            throw new RequisicaoInvalidaException(
                    "dataInicio não pode ser posterior a dataFim.");
        }
    }

    private int calcularDelta(MovimentacaoRequest request, int quantidade) {
        return switch (request.tipo()) {
            case ENTRADA -> quantidade;
            case SAIDA -> -quantidade;
            case AJUSTE -> request.sentido() == SentidoAjuste.CREDITO ? quantidade : -quantidade;
        };
    }

    private MovimentacaoResponse mapear(Movimentacao movimentacao) {
        return new MovimentacaoResponse(
                movimentacao.getId(),
                movimentacao.getPastilha().getId(),
                movimentacao.getPastilha().getCodigo(),
                movimentacao.getTipo(),
                movimentacao.getQuantidade(),
                movimentacao.getMotivo(),
                movimentacao.getMotivoAjuste(),
                movimentacao.getSentido(),
                movimentacao.getFornecedor() == null ? null : movimentacao.getFornecedor().getId(),
                movimentacao.getSaldoAposMovimentacao(),
                movimentacao.getDataHora(),
                movimentacao.getUsuario().getId(),
                movimentacao.getUsuario().getNome());
    }
}