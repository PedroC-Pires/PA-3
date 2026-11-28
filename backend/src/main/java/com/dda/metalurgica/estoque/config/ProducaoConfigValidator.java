package com.dda.metalurgica.estoque.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class ProducaoConfigValidator implements InitializingBean {

    private static final String JWT_DEV =
            "c2VjdXJvLWRkYS1tZXRhbHVyZ2ljYS1jaGF2ZS1zZWNyZXQtMzItYnl0ZXMh";
    private static final String SENHA_GERENTE_DEV = "gerente123";

    @Value("${jwt.secret:}")
    private String jwtSecret;

    @Value("${bootstrap.gerente.senha:}")
    private String senhaGerente;

    @Override
    public void afterPropertiesSet() {
        if (jwtSecret == null || jwtSecret.isBlank() || JWT_DEV.equals(jwtSecret.trim())) {
            throw new IllegalStateException(
                    "JWT_SECRET deve ser definido com um valor exclusivo em produção.");
        }
        if (senhaGerente == null || senhaGerente.isBlank()
                || SENHA_GERENTE_DEV.equals(senhaGerente)) {
            throw new IllegalStateException(
                    "BOOTSTRAP_GERENTE_SENHA deve ser definida com um valor exclusivo em produção.");
        }
    }
}
