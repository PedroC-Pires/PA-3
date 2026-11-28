package com.dda.metalurgica.estoque.dto;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public record PaginacaoResponse<T>(
        List<T> conteudo,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas,
        boolean ultima
) {

    public static <T> PaginacaoResponse<T> de(Page<T> pagina) {
        return new PaginacaoResponse<>(
                pagina.getContent(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages(),
                pagina.isLast());
    }

    public static <T> PaginacaoResponse<T> deLista(List<T> lista, Pageable paginacao) {
        int total = lista.size();
        int inicio = (int) Math.min(paginacao.getOffset(), total);
        int fim = Math.min(inicio + paginacao.getPageSize(), total);
        return new PaginacaoResponse<>(
                List.copyOf(lista.subList(inicio, fim)),
                paginacao.getPageNumber(),
                paginacao.getPageSize(),
                total,
                total == 0 ? 0 : (int) Math.ceil((double) total / paginacao.getPageSize()),
                fim >= total);
    }
}
