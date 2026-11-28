package com.dda.metalurgica.estoque.util;

import com.dda.metalurgica.estoque.exception.RequisicaoInvalidaException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PaginacaoUtil {

    public static final int TAMANHO_PADRAO = 20;
    public static final int TAMANHO_MAXIMO = 100;

    public static final Map<String, String> CAMPOS_PASTILHA = Map.ofEntries(
            Map.entry("id", "id"),
            Map.entry("codigo", "codigo"),
            Map.entry("descricao", "descricao"),
            Map.entry("aplicacao", "aplicacao"),
            Map.entry("fabricante", "fabricante.nome"),
            Map.entry("fabricanteid", "fabricante.id"),
            Map.entry("estoqueminimo", "estoqueMinimo"),
            Map.entry("saldoatual", "saldoAtual"),
            Map.entry("ativo", "ativo"));

    public static final Map<String, String> CAMPOS_MOVIMENTACAO = Map.ofEntries(
            Map.entry("id", "id"),
            Map.entry("datahora", "dataHora"),
            Map.entry("tipo", "tipo"),
            Map.entry("quantidade", "quantidade"),
            Map.entry("pastilhaid", "pastilha.id"),
            Map.entry("pastilhacodigo", "pastilha.codigo"),
            Map.entry("saldoaposmovimentacao", "saldoAposMovimentacao"),
            Map.entry("usuarionome", "usuario.nome"));

    public static final Map<String, String> CAMPOS_AUDITORIA = Map.ofEntries(
            Map.entry("id", "id"),
            Map.entry("datahora", "dataHora"),
            Map.entry("acao", "acao"),
            Map.entry("recurso", "recurso"),
            Map.entry("detalhes", "detalhes"),
            Map.entry("usuarionome", "usuario.nome"));

    public static final Map<String, String> CAMPOS_FABRICANTE = Map.ofEntries(
            Map.entry("id", "id"),
            Map.entry("nome", "nome"),
            Map.entry("cnpj", "cnpj"),
            Map.entry("email", "email"),
            Map.entry("ativo", "ativo"));

    public static final Map<String, String> CAMPOS_FORNECEDOR = Map.ofEntries(
            Map.entry("id", "id"),
            Map.entry("nome", "nome"),
            Map.entry("cnpj", "cnpj"),
            Map.entry("email", "email"),
            Map.entry("ativo", "ativo"));

    public static final Map<String, String> CAMPOS_USUARIO = Map.ofEntries(
            Map.entry("id", "id"),
            Map.entry("nome", "nome"),
            Map.entry("email", "email"),
            Map.entry("perfil", "perfil"),
            Map.entry("ativo", "ativo"));

    public static final Map<String, String> CAMPOS_ALERTA = Map.ofEntries(
            Map.entry("id", "id"),
            Map.entry("codigo", "codigo"),
            Map.entry("descricao", "descricao"),
            Map.entry("saldoatual", "saldoAtual"),
            Map.entry("estoqueminimo", "estoqueMinimo"),
            Map.entry("faltante", "faltante"),
            Map.entry("situacao", "situacao"));

    public static final Map<String, String> CAMPOS_RELATORIO_CONSUMO = Map.ofEntries(
            Map.entry("pastilhaid", "pastilhaId"),
            Map.entry("codigo", "codigo"),
            Map.entry("descricao", "descricao"),
            Map.entry("quantidadeconsumida", "quantidadeConsumida"),
            Map.entry("datainicio", "dataInicio"),
            Map.entry("datafim", "dataFim"));

    public static final Map<String, String> CAMPOS_RELATORIO_REPOSICAO = Map.ofEntries(
            Map.entry("pastilhaid", "pastilhaId"),
            Map.entry("codigo", "codigo"),
            Map.entry("descricao", "descricao"),
            Map.entry("saldoatual", "saldoAtual"),
            Map.entry("estoqueminimo", "estoqueMinimo"),
            Map.entry("faltante", "faltante"));

    public static final List<Sort.Order> ORDEM_PASTILHA =
            List.of(Sort.Order.asc("codigo"), Sort.Order.asc("id"));
    public static final List<Sort.Order> ORDEM_MOVIMENTACAO =
            List.of(Sort.Order.desc("dataHora"), Sort.Order.desc("id"));
    public static final List<Sort.Order> ORDEM_AUDITORIA =
            List.of(Sort.Order.desc("dataHora"), Sort.Order.desc("id"));
    public static final List<Sort.Order> ORDEM_CADASTRO =
            List.of(Sort.Order.asc("nome"), Sort.Order.asc("id"));
    public static final List<Sort.Order> ORDEM_ALERTA =
            List.of(Sort.Order.asc("codigo"), Sort.Order.asc("id"));
    public static final List<Sort.Order> ORDEM_RELATORIO_CONSUMO =
            List.of(Sort.Order.asc("codigo"), Sort.Order.asc("pastilhaId"));
    public static final List<Sort.Order> ORDEM_RELATORIO_REPOSICAO =
            List.of(Sort.Order.asc("codigo"), Sort.Order.asc("pastilhaId"));

    private PaginacaoUtil() {
    }

    public static boolean requisitada(Integer pagina, Integer tamanho, String ordenacao,
                                      String direcao) {
        return pagina != null || tamanho != null || ordenacao != null || direcao != null;
    }

    public static Pageable pageable(Integer pagina, Integer tamanho, String ordenacao,
                                    String direcao, Map<String, String> campos,
                                    List<Sort.Order> ordemPadrao) {
        int numeroPagina = pagina == null ? 0 : pagina;
        if (numeroPagina < 0) {
            throw new RequisicaoInvalidaException("page deve ser maior ou igual a zero.");
        }

        int tamanhoPagina = tamanho == null ? TAMANHO_PADRAO : tamanho;
        if (tamanhoPagina < 1 || tamanhoPagina > TAMANHO_MAXIMO) {
            throw new RequisicaoInvalidaException(
                    "size deve estar entre 1 e " + TAMANHO_MAXIMO + ".");
        }

        Sort.Direction sentido = direcao(direcao, ordemPadrao.get(0).getDirection());
        List<Sort.Order> ordens;
        if (ordenacao == null || ordenacao.isBlank()) {
            ordens = ordemPadrao.stream()
                    .map(ordem -> new Sort.Order(sentido, ordem.getProperty()))
                    .toList();
        } else {
            String chave = ordenacao.trim().toLowerCase(Locale.ROOT);
            String propriedade = campos.get(chave);
            if (propriedade == null) {
                throw new RequisicaoInvalidaException(
                        "Campo de ordenação inválido: " + ordenacao + ".");
            }
            String desempate = ordemPadrao.get(ordemPadrao.size() - 1).getProperty();
            ordens = propriedade.equals(desempate)
                    ? List.of(new Sort.Order(sentido, propriedade))
                    : List.of(new Sort.Order(sentido, propriedade),
                            new Sort.Order(sentido, desempate));
        }
        return PageRequest.of(numeroPagina, tamanhoPagina, Sort.by(ordens));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <T> void ordenarLista(List<T> lista, Sort ordens) {
        if (ordens.isUnsorted() || lista.size() < 2) {
            return;
        }
        Comparator<T> comparador = null;
        for (Sort.Order ordem : ordens) {
            Comparator<T> atual = (primeiro, segundo) -> {
                Object valorA = new BeanWrapperImpl(primeiro).getPropertyValue(ordem.getProperty());
                Object valorB = new BeanWrapperImpl(segundo).getPropertyValue(ordem.getProperty());
                if (valorA == null && valorB == null) {
                    return 0;
                }
                if (valorA == null) {
                    return ordem.isAscending() ? 1 : -1;
                }
                if (valorB == null) {
                    return ordem.isAscending() ? -1 : 1;
                }
                int comparacao;
                if (valorA instanceof Comparable && valorA.getClass().isInstance(valorB)) {
                    comparacao = ((Comparable) valorA).compareTo(valorB);
                } else {
                    comparacao = valorA.toString().compareTo(valorB.toString());
                }
                return ordem.isAscending() ? comparacao : -comparacao;
            };
            comparador = comparador == null ? atual : comparador.thenComparing(atual);
        }
        lista.sort(comparador);
    }

    private static Sort.Direction direcao(String valor, Sort.Direction padrao) {
        if (valor == null || valor.isBlank()) {
            return padrao;
        }
        try {
            return Sort.Direction.fromString(valor);
        } catch (IllegalArgumentException ex) {
            throw new RequisicaoInvalidaException("direcao deve ser ASC ou DESC.");
        }
    }
}
