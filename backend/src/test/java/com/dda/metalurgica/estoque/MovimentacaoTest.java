package com.dda.metalurgica.estoque;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dda.metalurgica.estoque.domain.Fabricante;
import com.dda.metalurgica.estoque.domain.Perfil;
import com.dda.metalurgica.estoque.domain.Pastilha;
import com.dda.metalurgica.estoque.domain.Usuario;
import com.dda.metalurgica.estoque.repository.AuditoriaRepository;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

class MovimentacaoTest extends IntegrationTestBase {

    @Autowired
    private AuditoriaRepository auditoriaRepository;

    @Test
    void entradaESaidaAtualizamSaldoEGeramAuditoria() throws Exception {
        Usuario operador = salvarUsuario(Perfil.OPERADOR);
        Fabricante fabricante = salvarFabricante();
        Pastilha pastilha = salvarPastilha(fabricante, 10);
        long auditoriasAntes = auditoriaRepository.count();

        mockMvc.perform(post("/movimentacoes")
                        .header("Authorization", "Bearer " + token(operador))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pastilhaId":%d,"tipo":"ENTRADA","quantidade":5,"motivo":"NF-001"}
                                """.formatted(pastilha.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldoAposMovimentacao").value(15))
                .andExpect(jsonPath("$.codigoPastilha").value(pastilha.getCodigo()))
                .andExpect(jsonPath("$.nomeUsuario").value(operador.getNome()));

        mockMvc.perform(post("/movimentacoes")
                        .header("Authorization", "Bearer " + token(operador))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pastilhaId":%d,"tipo":"SAIDA","quantidade":4,"motivo":"OP-001"}
                                """.formatted(pastilha.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldoAposMovimentacao").value(11));

        assertThat(pastilhaRepository.findById(pastilha.getId()).orElseThrow().getSaldoAtual())
                .isEqualTo(11);
        assertThat(auditoriaRepository.count()).isEqualTo(auditoriasAntes + 2);
    }

    @Test
    void saidaAcimaDoSaldoRetorna422() throws Exception {
        Usuario operador = salvarUsuario(Perfil.OPERADOR);
        Pastilha pastilha = salvarPastilha(salvarFabricante(), 3);

        mockMvc.perform(post("/movimentacoes")
                        .header("Authorization", "Bearer " + token(operador))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pastilhaId":%d,"tipo":"SAIDA","quantidade":4,"motivo":"OP-002"}
                                """.formatted(pastilha.getId())))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.erro").value("SaldoInsuficiente"));

        assertThat(pastilhaRepository.findById(pastilha.getId()).orElseThrow().getSaldoAtual())
                .isEqualTo(3);
    }

    @Test
    void operadorNaoPodeRegistrarAjuste() throws Exception {
        Usuario operador = salvarUsuario(Perfil.OPERADOR);
        Pastilha pastilha = salvarPastilha(salvarFabricante(), 5);

        mockMvc.perform(post("/movimentacoes")
                        .header("Authorization", "Bearer " + token(operador))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pastilhaId":%d,"tipo":"AJUSTE","quantidade":1,
                                 "motivo":"Correção","motivoAjuste":"ERRO_DE_CONTAGEM",
                                 "sentido":"CREDITO"}
                                """.formatted(pastilha.getId())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erro").value("AcessoNegado"));
    }

    @Test
    void gerenteRegistraAjusteComCredito() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);
        Pastilha pastilha = salvarPastilha(salvarFabricante(), 5);

        mockMvc.perform(post("/movimentacoes")
                        .header("Authorization", "Bearer " + token(gerente))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pastilhaId":%d,"tipo":"AJUSTE","quantidade":2,
                                 "motivo":"Correção","motivoAjuste":"ERRO_DE_CONTAGEM",
                                 "sentido":"CREDITO"}
                                """.formatted(pastilha.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldoAposMovimentacao").value(7))
                .andExpect(jsonPath("$.sentido").value("CREDITO"));
    }

    @Test
    void ajusteSemMotivoRetorna400() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);
        Pastilha pastilha = salvarPastilha(salvarFabricante(), 5);

        mockMvc.perform(post("/movimentacoes")
                        .header("Authorization", "Bearer " + token(gerente))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pastilhaId":%d,"tipo":"AJUSTE","quantidade":2,
                                 "sentido":"CREDITO"}
                                """.formatted(pastilha.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("RequisicaoInvalida"));
    }

    @Test
    void codigoDuplicadoRetorna409() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);
        Fabricante fabricante = salvarFabricante();
        Pastilha pastilha = salvarPastilha(fabricante, 0);

        mockMvc.perform(post("/pastilhas")
                        .header("Authorization", "Bearer " + token(gerente))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"codigo":"%s","descricao":"Duplicada",
                                 "fabricanteId":%d,"estoqueMinimo":1}
                                """.formatted(pastilha.getCodigo(), fabricante.getId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("Conflito"));
    }

    @Test
    void alertasRefletemSaldoAbaixoDoMinimo() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);
        Pastilha pastilha = salvarPastilha(salvarFabricante(), 1);

        mockMvc.perform(get("/alertas")
                        .header("Authorization", "Bearer " + token(gerente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath(
                                "$[?(@.pastilhaId == %d)].situacao".formatted(pastilha.getId()))
                        .value("ABAIXO_DO_MINIMO"));
    }
}