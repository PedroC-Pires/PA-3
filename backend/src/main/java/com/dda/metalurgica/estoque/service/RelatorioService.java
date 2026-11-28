package com.dda.metalurgica.estoque.service;

import com.dda.metalurgica.estoque.domain.Movimentacao;
import com.dda.metalurgica.estoque.domain.Pastilha;
import com.dda.metalurgica.estoque.domain.TipoMovimentacao;
import com.dda.metalurgica.estoque.dto.MovimentacaoResponse;
import com.dda.metalurgica.estoque.dto.PaginacaoResponse;
import com.dda.metalurgica.estoque.dto.RelatorioConsumo;
import com.dda.metalurgica.estoque.dto.RelatorioReposicao;
import com.dda.metalurgica.estoque.exception.RequisicaoInvalidaException;
import com.dda.metalurgica.estoque.repository.MovimentacaoRepository;
import com.dda.metalurgica.estoque.repository.PastilhaRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dda.metalurgica.estoque.util.PaginacaoUtil;

@Service
public class RelatorioService {

    private final MovimentacaoRepository movimentacaoRepository;
    private final PastilhaRepository pastilhaRepository;
    private final MovimentacaoService movimentacaoService;

    public RelatorioService(MovimentacaoRepository movimentacaoRepository,
                            PastilhaRepository pastilhaRepository,
                            MovimentacaoService movimentacaoService) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.pastilhaRepository = pastilhaRepository;
        this.movimentacaoService = movimentacaoService;
    }

    @Transactional(readOnly = true)
    public List<RelatorioConsumo> consumo(LocalDate dataInicio, LocalDate dataFim) {
        validarPeriodo(dataInicio, dataFim);
        Map<Long, RelatorioConsumo> totale = new LinkedHashMap<>();

        for (Movimentacao movimentacao : movimentacaoRepository.filtrar(
                null, TipoMovimentacao.SAIDA,
                dataInicio.atStartOfDay(), dataFim.atTime(LocalTime.MAX))) {
            Pastilha pastilha = movimentacao.getPastilha();
            RelatorioConsumo atual = totale.computeIfAbsent(pastilha.getId(), id ->
                    new RelatorioConsumo(id, pastilha.getCodigo(), pastilha.getDescricao(),
                            0, dataInicio, dataFim));
            totale.put(pastilha.getId(), new RelatorioConsumo(
                    atual.pastilhaId(), atual.codigo(), atual.descricao(),
                    atual.quantidadeConsumida() + movimentacao.getQuantidade(),
                    dataInicio, dataFim));
        }

        return new ArrayList<>(totale.values());
    }

    @Transactional(readOnly = true)
    public List<RelatorioReposicao> reposicao() {
        return pastilhaRepository.encontrarCriticas().stream()
                .map(p -> new RelatorioReposicao(
                        p.getId(),
                        p.getCodigo(),
                        p.getDescricao(),
                        p.getSaldoAtual(),
                        p.getEstoqueMinimo(),
                        Math.max(0, p.getEstoqueMinimo() - p.getSaldoAtual())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MovimentacaoResponse> movimentacoes(Long pastilhaId, LocalDate dataInicio,
                                                    LocalDate dataFim) {
        validarPeriodo(dataInicio, dataFim);
        return movimentacaoService.listar(pastilhaId, null,
                dataInicio.atStartOfDay(), dataFim.atTime(LocalTime.MAX));
    }

    @Transactional(readOnly = true)
    public PaginacaoResponse<RelatorioConsumo> consumoPaginado(
            LocalDate dataInicio, LocalDate dataFim, Pageable paginacao) {
        List<RelatorioConsumo> lista = new ArrayList<>(consumo(dataInicio, dataFim));
        PaginacaoUtil.ordenarLista(lista, paginacao.getSort());
        return PaginacaoResponse.deLista(lista, paginacao);
    }

    @Transactional(readOnly = true)
    public PaginacaoResponse<RelatorioReposicao> reposicaoPaginado(Pageable paginacao) {
        List<RelatorioReposicao> lista = new ArrayList<>(reposicao());
        PaginacaoUtil.ordenarLista(lista, paginacao.getSort());
        return PaginacaoResponse.deLista(lista, paginacao);
    }

    @Transactional(readOnly = true)
    public PaginacaoResponse<MovimentacaoResponse> movimentacoesPaginado(
            Long pastilhaId, LocalDate dataInicio, LocalDate dataFim, Pageable paginacao) {
        validarPeriodo(dataInicio, dataFim);
        return movimentacaoService.listarPaginado(
                pastilhaId, null, dataInicio.atStartOfDay(), dataFim.atTime(LocalTime.MAX),
                paginacao);
    }

    private void validarPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null) {
            throw new RequisicaoInvalidaException("Informe dataInicio e dataFim.");
        }
        if (inicio.isAfter(fim)) {
            throw new RequisicaoInvalidaException(
                    "dataInicio não pode ser posterior a dataFim.");
        }
    }
}