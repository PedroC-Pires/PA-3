package com.dda.metalurgica.estoque.service;

import com.dda.metalurgica.estoque.domain.Pastilha;
import com.dda.metalurgica.estoque.domain.SituacaoAlerta;
import com.dda.metalurgica.estoque.dto.AlertaEstoque;
import com.dda.metalurgica.estoque.dto.PaginacaoResponse;
import com.dda.metalurgica.estoque.repository.PastilhaRepository;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AlertaService {

    private final PastilhaRepository pastilhaRepository;

    public AlertaService(PastilhaRepository pastilhaRepository) {
        this.pastilhaRepository = pastilhaRepository;
    }

    @Transactional(readOnly = true)
    public List<AlertaEstoque> listar() {
        return pastilhaRepository.encontrarCriticas().stream()
                .map(this::mapear)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaginacaoResponse<AlertaEstoque> listarPaginado(Pageable paginacao) {
        return PaginacaoResponse.de(pastilhaRepository.encontrarCriticas(paginacao)
                .map(this::mapear));
    }

    private AlertaEstoque mapear(Pastilha pastilha) {
        SituacaoAlerta situacao = pastilha.getSaldoAtual() == 0
                ? SituacaoAlerta.ZERADO
                : SituacaoAlerta.ABAIXO_DO_MINIMO;
        int faltante = Math.max(0, pastilha.getEstoqueMinimo() - pastilha.getSaldoAtual());
        return new AlertaEstoque(
                pastilha.getId(),
                pastilha.getCodigo(),
                pastilha.getDescricao(),
                pastilha.getSaldoAtual(),
                pastilha.getEstoqueMinimo(),
                faltante,
                situacao);
    }
}