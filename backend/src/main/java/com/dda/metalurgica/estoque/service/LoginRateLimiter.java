package com.dda.metalurgica.estoque.service;

import com.dda.metalurgica.estoque.exception.LimiteExcedidoException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LoginRateLimiter {

    private final int maxAttempts;
    private final long windowSeconds;
    private final Map<String, Janela> tentativas = new ConcurrentHashMap<>();

    public LoginRateLimiter(
            @Value("${security.login.max-attempts:5}") int maxAttempts,
            @Value("${security.login.window-seconds:900}") long windowSeconds) {
        this.maxAttempts = maxAttempts;
        this.windowSeconds = windowSeconds;
    }

    public void verificar(String email, String ip) {
        Janela janela = tentativas.get(chave(email, ip));
        if (janela != null && janela.inicio.plusSeconds(windowSeconds).isAfter(Instant.now())
                && janela.contador >= maxAttempts) {
            throw new LimiteExcedidoException(
                    "Muitas tentativas de login. Tente novamente em alguns minutos.");
        }
    }

    public void registrarFalha(String email, String ip) {
        String chave = chave(email, ip);
        Instant agora = Instant.now();
        tentativas.compute(chave, (k, janela) -> {
            if (janela == null || !janela.inicio.plusSeconds(windowSeconds).isAfter(agora)) {
                return new Janela(agora, 1);
            }
            return new Janela(janela.inicio, janela.contador + 1);
        });
        limparAntigas(agora);
    }

    public void limpar(String email, String ip) {
        tentativas.remove(chave(email, ip));
    }

    private String chave(String email, String ip) {
        return (email == null ? "" : email.trim().toLowerCase()) + "|" + (ip == null ? "" : ip);
    }

    private void limparAntigas(Instant agora) {
        tentativas.entrySet().removeIf(entry ->
                !entry.getValue().inicio.plusSeconds(windowSeconds).isAfter(agora));
    }

    private record Janela(Instant inicio, int contador) {
    }
}