package com.dda.metalurgica.estoque;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dda.metalurgica.estoque.domain.Perfil;
import com.dda.metalurgica.estoque.domain.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class SegurancaTest extends IntegrationTestBase {

    @Test
    void loginGerenteRetornaToken() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"gerente@dda.com.br","senha":"gerente123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.expiraEm").value(900))
                .andExpect(jsonPath("$.usuario.perfil").value("GERENTE"))
                .andExpect(jsonPath("$.usuario.senha").doesNotExist());
    }

    @Test
    void endpointSemTokenRetorna401Padronizado() throws Exception {
        mockMvc.perform(get("/pastilhas"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.erro").value("NaoAutorizado"))
                .andExpect(jsonPath("$.mensagem").isNotEmpty());
    }

    @Test
    void operadorNaoAcessaRotasDeGerente() throws Exception {
        Usuario operador = salvarUsuario(Perfil.OPERADOR);

        mockMvc.perform(get("/alertas")
                        .header("Authorization", "Bearer " + token(operador)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.erro").value("AcessoNegado"));

        mockMvc.perform(get("/relatorios/consumo")
                        .param("dataInicio", "2026-01-01")
                        .param("dataFim", "2026-01-31")
                        .header("Authorization", "Bearer " + token(operador)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erro").value("AcessoNegado"));
    }

    @Test
    void operadorPodeConsultarHistoricoMasNaoRegistrarAjuste() throws Exception {
        Usuario operador = salvarUsuario(Perfil.OPERADOR);
        String token = token(operador);

        mockMvc.perform(get("/movimentacoes")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mockMvc.perform(post("/movimentacoes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pastilhaId":1,"tipo":"AJUSTE","quantidade":1,
                                 "motivo":"Teste","motivoAjuste":"OUTRO","sentido":"CREDITO"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erro").value("AcessoNegado"));
    }

    @Test
    void tokenDeUsuarioInativadoRetorna401() throws Exception {
        Usuario operador = salvarUsuario(Perfil.OPERADOR);
        String token = token(operador);
        operador.setAtivo(false);
        usuarioRepository.save(operador);

        mockMvc.perform(get("/pastilhas")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.erro").value("NaoAutorizado"));
    }

    @Test
    void loginExcedeLimiteERetorna429() throws Exception {
        String corpo = """
                {"email":"bloqueado@teste.com","senha":"senha-errada"}
                """;

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(corpo))
                    .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.status").value(429))
                .andExpect(jsonPath("$.erro").value("LimiteExcedido"));
    }
}