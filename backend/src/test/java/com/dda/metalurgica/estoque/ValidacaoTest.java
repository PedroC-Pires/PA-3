package com.dda.metalurgica.estoque;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dda.metalurgica.estoque.domain.Perfil;
import com.dda.metalurgica.estoque.domain.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class ValidacaoTest extends IntegrationTestBase {

    @Test
    void idNaoNumericoRetorna400() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);

        mockMvc.perform(get("/pastilhas/abc")
                        .header("Authorization", "Bearer " + token(gerente)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("RequisicaoInvalida"));
    }

    @Test
    void enumInvalidoRetorna400() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);

        mockMvc.perform(get("/movimentacoes")
                        .param("tipo", "XYZ")
                        .header("Authorization", "Bearer " + token(gerente)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("RequisicaoInvalida"));
    }

    @Test
    void periodoInvertidoRetorna400() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);

        mockMvc.perform(get("/movimentacoes")
                        .param("dataInicio", "2026-02-01T10:00:00")
                        .param("dataFim", "2026-01-01T10:00:00")
                        .header("Authorization", "Bearer " + token(gerente)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("RequisicaoInvalida"));
    }

    @Test
    void parametroObrigatorioAusenteRetorna400() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);

        mockMvc.perform(get("/relatorios/consumo")
                        .param("dataInicio", "2026-01-01")
                        .header("Authorization", "Bearer " + token(gerente)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("RequisicaoInvalida"));
    }

    @Test
    void cnpjInvalidoRetorna400() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);

        mockMvc.perform(post("/fabricantes")
                        .header("Authorization", "Bearer " + token(gerente))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Fabricante CNPJ","cnpj":"11.222.333/0001-82"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("RequisicaoInvalida"));
    }

    @Test
    void senhaSemNumeroRetorna400() throws Exception {
        Usuario gerente = salvarUsuario(Perfil.GERENTE);

        mockMvc.perform(post("/usuarios")
                        .header("Authorization", "Bearer " + token(gerente))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Usuario Fraco","email":"fraco@teste.com",
                                 "senha":"apenasletras","perfil":"OPERADOR"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("RequisicaoInvalida"));
    }
}
