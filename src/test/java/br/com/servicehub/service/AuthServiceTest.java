package br.com.servicehub.service;

import br.com.servicehub.Fixtures;
import br.com.servicehub.dto.CadastroRequest;
import br.com.servicehub.dto.LoginRequest;
import br.com.servicehub.dto.UsuarioResponse;
import br.com.servicehub.exception.DadosInvalidosException;
import br.com.servicehub.exception.EmailJaCadastradoException;
import br.com.servicehub.model.Papel;
import br.com.servicehub.model.Usuario;
import br.com.servicehub.repository.UsuarioRepository;
import br.com.servicehub.security.TokenService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarios;
    @Mock
    private PasswordEncoder encoder;
    @Mock
    private TokenService tokens;

    @InjectMocks
    private AuthService service;

    private CadastroRequest cadastro(String email, Papel papel) {
        return new CadastroRequest("Maria Silva", email, "Senha123", papel);
    }

    @Test
    @DisplayName("RN01 - e-mail repetido (ignorando maiúsculas) responde 409")
    void emailRepetido() {
        when(usuarios.existsByEmailIgnoreCase("maria@x.com")).thenReturn(true);

        assertThatThrownBy(() -> service.cadastrar(cadastro("  Maria@X.com ", Papel.CLIENT)))
                .isInstanceOf(EmailJaCadastradoException.class);
        verify(usuarios, never()).save(any());
    }

    @Test
    @DisplayName("RN01 - e-mail é gravado normalizado (trim + minúsculas)")
    void emailNormalizado() {
        when(usuarios.existsByEmailIgnoreCase("maria@x.com")).thenReturn(false);
        when(encoder.encode("Senha123")).thenReturn("$2a$10$hash");
        when(usuarios.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));

        UsuarioResponse resposta = service.cadastrar(cadastro("  Maria@X.com ", Papel.PROVIDER));

        assertThat(resposta.email()).isEqualTo("maria@x.com");
        assertThat(resposta.role()).isEqualTo(Papel.PROVIDER);
    }

    @Test
    @DisplayName("RN02 - a senha é gravada só como hash BCrypt")
    void senhaComoHash() {
        when(usuarios.existsByEmailIgnoreCase("maria@x.com")).thenReturn(false);
        when(encoder.encode("Senha123")).thenReturn("$2a$10$hash");
        when(usuarios.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));

        service.cadastrar(cadastro("maria@x.com", Papel.CLIENT));

        ArgumentCaptor<Usuario> salvo = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(salvo.capture());
        assertThat(salvo.getValue().getPasswordHash()).isEqualTo("$2a$10$hash").isNotEqualTo("Senha123");
    }

    @Test
    @DisplayName("RN02 - o DTO de resposta não tem campo de senha")
    void respostaSemSenha() {
        assertThat(UsuarioResponse.class.getRecordComponents())
                .extracting(c -> c.getName().toLowerCase())
                .noneMatch(nome -> nome.contains("password") || nome.contains("senha"));
    }

    @Test
    @DisplayName("RN03 - cadastro como ADMIN responde 400")
    void cadastroAdmin() {
        assertThatThrownBy(() -> service.cadastrar(cadastro("maria@x.com", Papel.ADMIN)))
                .isInstanceOf(DadosInvalidosException.class);
        verify(usuarios, never()).save(any());
    }

    @Test
    @DisplayName("Login com senha errada responde 401")
    void senhaErrada() {
        Usuario u = Fixtures.usuario(1L, Papel.CLIENT);
        when(usuarios.findByEmailIgnoreCase("usuario1@teste.com")).thenReturn(Optional.of(u));
        when(encoder.matches("Errada123", u.getPasswordHash())).thenReturn(false);

        assertThatThrownBy(() -> service.login(new LoginRequest("usuario1@teste.com", "Errada123")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("RN11 - usuário inativo não faz login")
    void inativoNaoLoga() {
        Usuario u = Fixtures.usuario(1L, Papel.CLIENT);
        u.setActive(false);
        when(usuarios.findByEmailIgnoreCase("usuario1@teste.com")).thenReturn(Optional.of(u));
        when(encoder.matches("Senha123", u.getPasswordHash())).thenReturn(true);

        assertThatThrownBy(() -> service.login(new LoginRequest("usuario1@teste.com", "Senha123")))
                .isInstanceOf(DisabledException.class);
        verify(tokens, never()).gerar(any());
    }
}
