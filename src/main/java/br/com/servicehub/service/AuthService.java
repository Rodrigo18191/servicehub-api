package br.com.servicehub.service;

import br.com.servicehub.dto.CadastroRequest;
import br.com.servicehub.dto.LoginRequest;
import br.com.servicehub.dto.TokenResponse;
import br.com.servicehub.dto.UsuarioResponse;
import br.com.servicehub.exception.DadosInvalidosException;
import br.com.servicehub.exception.EmailJaCadastradoException;
import br.com.servicehub.exception.RecursoNaoEncontradoException;
import br.com.servicehub.model.Papel;
import br.com.servicehub.model.Usuario;
import br.com.servicehub.repository.UsuarioRepository;
import br.com.servicehub.security.TokenService;
import br.com.servicehub.security.UsuarioAutenticado;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/** Cadastro, login e "quem sou eu". */
@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final TokenService tokens;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, TokenService tokens) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    /** E-mail sempre gravado sem espaços e em minúsculas: Maria@X.com e maria@x.com são a mesma conta. */
    public static String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public UsuarioResponse cadastrar(CadastroRequest dados) {
        // RN03: ninguém se cadastra como ADMIN
        if (dados.role() == Papel.ADMIN) {
            throw new DadosInvalidosException("role", "No cadastro, o papel deve ser CLIENT ou PROVIDER.");
        }
        String email = normalizarEmail(dados.email());
        // RN01: e-mail único
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new EmailJaCadastradoException(email);
        }

        Usuario usuario = new Usuario();
        usuario.setFullName(dados.fullName().trim());
        usuario.setEmail(email);
        usuario.setPasswordHash(encoder.encode(dados.password())); // RN02: só o hash BCrypt
        usuario.setRole(dados.role());

        return UsuarioResponse.from(usuarios.save(usuario));
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest dados) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(normalizarEmail(dados.email()))
                .filter(u -> encoder.matches(dados.password(), u.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("E-mail ou senha inválidos"));
        // RN11: conta desativada não faz login
        if (!usuario.isAtivo()) {
            throw new DisabledException("Conta desativada");
        }
        return tokens.gerar(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse eu(UsuarioAutenticado quem) {
        return usuarios.findById(quem.getId())
                .map(UsuarioResponse::from)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
    }
}
