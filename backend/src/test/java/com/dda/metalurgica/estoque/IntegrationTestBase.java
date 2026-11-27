package com.dda.metalurgica.estoque;

import com.dda.metalurgica.estoque.config.JwtService;
import com.dda.metalurgica.estoque.domain.Fabricante;
import com.dda.metalurgica.estoque.domain.Perfil;
import com.dda.metalurgica.estoque.domain.Pastilha;
import com.dda.metalurgica.estoque.domain.Usuario;
import com.dda.metalurgica.estoque.repository.FabricanteRepository;
import com.dda.metalurgica.estoque.repository.PastilhaRepository;
import com.dda.metalurgica.estoque.repository.UsuarioRepository;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class IntegrationTestBase {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JwtService jwtService;

    @Autowired
    protected UsuarioRepository usuarioRepository;

    @Autowired
    protected FabricanteRepository fabricanteRepository;

    @Autowired
    protected PastilhaRepository pastilhaRepository;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    protected Usuario salvarUsuario(Perfil perfil) {
        String sufixo = UUID.randomUUID().toString().substring(0, 8);
        return usuarioRepository.save(new Usuario(
                "Usuario " + sufixo,
                "usuario-" + sufixo + "@teste.com",
                passwordEncoder.encode("senha123"),
                perfil,
                true));
    }

    protected String token(Usuario usuario) {
        return jwtService.gerarToken(usuario);
    }

    protected Fabricante salvarFabricante() {
        String sufixo = UUID.randomUUID().toString().substring(0, 8);
        return fabricanteRepository.save(new Fabricante(
                "Fabricante " + sufixo, null, null, null, true));
    }

    protected Pastilha salvarPastilha(Fabricante fabricante, int saldo) {
        String sufixo = UUID.randomUUID().toString().substring(0, 8);
        Pastilha pastilha = new Pastilha(
                "PST-" + sufixo,
                "Pastilha de teste " + sufixo,
                fabricante,
                "Aplicação " + sufixo,
                2,
                true);
        pastilha.ajustarSaldo(saldo);
        return pastilhaRepository.save(pastilha);
    }
}