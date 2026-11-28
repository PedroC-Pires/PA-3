package com.dda.metalurgica.estoque.repository;

import com.dda.metalurgica.estoque.domain.Movimentacao;
import com.dda.metalurgica.estoque.domain.TipoMovimentacao;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {

    boolean existsByFornecedorId(Long fornecedorId);

    @Query("""
            select m from Movimentacao m
            where (:pastilhaId is null or m.pastilha.id = :pastilhaId)
              and (:tipo is null or m.tipo = :tipo)
              and (:dataInicio is null or m.dataHora >= :dataInicio)
              and (:dataFim is null or m.dataHora <= :dataFim)
            order by m.dataHora desc, m.id desc
            """)
    List<Movimentacao> filtrar(
            @Param("pastilhaId") Long pastilhaId,
            @Param("tipo") TipoMovimentacao tipo,
            @Param("dataInicio") LocalDateTime dataInicio,
            @Param("dataFim") LocalDateTime dataFim);

    @Query("""
            select m from Movimentacao m
            where (:pastilhaId is null or m.pastilha.id = :pastilhaId)
              and (:tipo is null or m.tipo = :tipo)
              and (:dataInicio is null or m.dataHora >= :dataInicio)
              and (:dataFim is null or m.dataHora <= :dataFim)
            """)
    Page<Movimentacao> filtrarPaginado(
            @Param("pastilhaId") Long pastilhaId,
            @Param("tipo") TipoMovimentacao tipo,
            @Param("dataInicio") LocalDateTime dataInicio,
            @Param("dataFim") LocalDateTime dataFim,
            Pageable pageable);
}