package br.com.servicehub.security;

import br.com.servicehub.model.Papel;
import br.com.servicehub.model.Usuario;
import br.com.servicehub.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * Cria o primeiro ADMIN no startup a partir de ADMIN_EMAIL / ADMIN_PASSWORD.
 * Assim a senha do admin nunca fica numa migração versionada no Git.
 * Se as variáveis não existirem, ou o e-mail já estiver cadastrado, não faz nada.
 */
@Component
public class AdminInicial implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInicial.class);

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final String email;
    private final String senha;
    private final String nome;

    public AdminInicial(UsuarioRepository usuarios, PasswordEncoder encoder,
                        @Value("${app.admin.email:}") String email,
                        @Value("${app.admin.password:}") String senha,
                        @Value("${app.admin.name:Administrador}") String nome) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.email = email;
        this.senha = senha;
        this.nome = nome;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isBlank() || senha.isBlank()) {
            log.info("ADMIN_EMAIL/ADMIN_PASSWORD não definidos: nenhum admin inicial criado.");
            return;
        }
        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
        if (usuarios.existsByEmailIgnoreCase(emailNormalizado)) {
            return;
        }
        Usuario admin = new Usuario();
        admin.setFullName(nome);
        admin.setEmail(emailNormalizado);
        admin.setPasswordHash(encoder.encode(senha));
        admin.setRole(Papel.ADMIN);
        usuarios.save(admin);
        log.info("Admin inicial criado: {}", emailNormalizado);
    }
}
