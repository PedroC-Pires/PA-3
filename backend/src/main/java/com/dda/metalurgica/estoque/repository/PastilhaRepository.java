package com.dda.metalurgica.estoque.repository;

import com.dda.metalurgica.estoque.domain.Pastilha;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PastilhaRepository extends JpaRepository<Pastilha, Long> {

    Optional<Pastilha> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);

    boolean existsByFabricanteId(Long fabricanteId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pastilha p where p.id = :id")
    Optional<Pastilha> findByIdForUpdate(@Param("id") Long id);

    @Query("select p from Pastilha p where p.ativo = true and p.saldoAtual <= p.estoqueMinimo order by p.codigo")
    List<Pastilha> encontrarCriticas();

    @Query("""
            select p from Pastilha p
            where (:codigo is null or upper(p.codigo) like upper(:codigo))
              and (:fabricanteId is null or p.fabricante.id = :fabricanteId)
              and (:abaixoDoMinimo = false or p.saldoAtual <= p.estoqueMinimo)
              and (:ativo is null or p.ativo = :ativo)
            order by p.codigo
            """)
    List<Pastilha> filtrar(
            @Param("codigo") String codigo,
            @Param("fabricanteId") Long fabricanteId,
            @Param("abaixoDoMinimo") boolean abaixoDoMinimo,
            @Param("ativo") Boolean ativo);

    @Query("""
            select p from Pastilha p
            where (:codigo is null or upper(p.codigo) like upper(:codigo))
              and (:fabricanteId is null or p.fabricante.id = :fabricanteId)
              and (:abaixoDoMinimo = false or p.saldoAtual <= p.estoqueMinimo)
              and (:ativo is null or p.ativo = :ativo)
            """)
    Page<Pastilha> filtrarPaginado(
            @Param("codigo") String codigo,
            @Param("fabricanteId") Long fabricanteId,
            @Param("abaixoDoMinimo") boolean abaixoDoMinimo,
            @Param("ativo") Boolean ativo,
            Pageable pageable);

    @Query("select p from Pastilha p where p.ativo = true and p.saldoAtual <= p.estoqueMinimo")
    Page<Pastilha> encontrarCriticas(Pageable pageable);
}