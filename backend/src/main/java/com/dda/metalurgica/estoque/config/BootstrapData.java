package com.dda.metalurgica.estoque.config;

import com.dda.metalurgica.estoque.domain.Perfil;
import com.dda.metalurgica.estoque.domain.Usuario;
import com.dda.metalurgica.estoque.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BootstrapData implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${bootstrap.gerente.nome:Administrador}")
    private String nome;
    @Value("${bootstrap.gerente.email:gerente@dda.com.br}")
    private String email;
    @Value("${bootstrap.gerente.senha:gerente123}")
    private String senha;

    public BootstrapData(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        String emailNormalizado = email.trim().toLowerCase();
        if (!usuarioRepository.existsByEmail(emailNormalizado)) {
            usuarioRepository.save(new Usuario(
                    nome, emailNormalizado, passwordEncoder.encode(senha), Perfil.GERENTE, true));
        }
    }
}