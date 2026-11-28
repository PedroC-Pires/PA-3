package com.dda.metalurgica.estoque;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dda.metalurgica.estoque.domain.Perfil;
import com.dda.metalurgica.estoque.domain.Usuario;
import com.jayway.jsonpath.JsonPath;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class PaginacaoTest extends IntegrationTestBase {

    @Test
    void listagemSemParametrosContinuaSendoArray() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);
        salvarPastilha(salvarFabricante(), 5);

        mockMvc.perform(get("/pastilhas")
                        .header("Authorization", "Bearer " + token(gerente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void listagemComPaginacaoRetornaMetadados() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);
        salvarPastilha(salvarFabricante(), 5);

        mockMvc.perform(get("/pastilhas")
                        .param("page", "0")
                        .param("size", "2")
                        .header("Authorization", "Bearer " + token(gerente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo").isArray())
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(2))
                .andExpect(jsonPath("$.totalElementos").isNumber())
                .andExpect(jsonPath("$.totalPaginas").isNumber())
                .andExpect(jsonPath("$.ultima").isBoolean());
    }

    @Test
    void tamanhoInvalidoRetorna400() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);

        mockMvc.perform(get("/pastilhas")
                        .param("size", "0")
                        .header("Authorization", "Bearer " + token(gerente)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("RequisicaoInvalida"));
    }

    @Test
    void campoDeOrdenacaoDesconhecidoRetorna400() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);

        mockMvc.perform(get("/pastilhas")
                        .param("sort", "naoExiste")
                        .header("Authorization", "Bearer " + token(gerente)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("RequisicaoInvalida"));
    }

    @Test
    void direcaoInvalidaRetorna400() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);

        mockMvc.perform(get("/movimentacoes")
                        .param("direcao", "LATERAL")
                        .header("Authorization", "Bearer " + token(gerente)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("RequisicaoInvalida"));
    }

    @Test
    void filtroAtivoFuncionaSemAlterarComportamentoPadrao() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);
        String token = token(gerente);
        var fabricante = salvarFabricante();
        var pastilhaInativa = salvarPastilha(fabricante, 5);

        pastilhaInativa.setAtivo(false);
        pastilhaRepository.save(pastilhaInativa);

        String filtrados = mockMvc.perform(get("/pastilhas")
                        .param("ativo", "true")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Map<String, Object>> listaFiltrada = JsonPath.read(filtrados, "$");
        assertThat(listaFiltrada)
                .noneMatch(item -> ((Number) item.get("id")).longValue()
                        == pastilhaInativa.getId());

        String todos = mockMvc.perform(get("/pastilhas")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Map<String, Object>> listaCompleta = JsonPath.read(todos, "$");
        assertThat(listaCompleta)
                .anyMatch(item -> ((Number) item.get("id")).longValue()
                        == pastilhaInativa.getId());
    }

    @Test
    void movimentacoesPaginadasSaoOrdenadasPeloTipo() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);
        String token = token(gerente);
        var pastilha = salvarPastilha(salvarFabricante(), 10);

        String primeira = mockMvc.perform(post("/movimentacoes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pastilhaId":%d,"tipo":"ENTRADA","quantidade":1,"motivo":"PAG-1"}
                                """.formatted(pastilha.getId())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String segunda = mockMvc.perform(post("/movimentacoes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pastilhaId":%d,"tipo":"SAIDA","quantidade":1,"motivo":"PAG-2"}
                                """.formatted(pastilha.getId())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        long primeiroId = ((Number) JsonPath.read(primeira, "$.id")).longValue();
        long segundoId = ((Number) JsonPath.read(segunda, "$.id")).longValue();

        mockMvc.perform(get("/movimentacoes")
                        .param("pastilhaId", pastilha.getId().toString())
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "id")
                        .param("direcao", "DESC")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo[0].id").value((int) segundoId))
                .andExpect(jsonPath("$.conteudo[1].id").value((int) primeiroId));
    }
}
