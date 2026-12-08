package br.com.servicehub.security;

import br.com.servicehub.model.Papel;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

/**
 * Quem está fazendo a requisição, montado a partir do JWT e conferido no banco a cada chamada.
 * Os services recebem este objeto para checar papel e dono do recurso (BOLA / OWASP API1).
 */
public class UsuarioAutenticado extends AbstractAuthenticationToken {

    private final Long id;
    private final String email;
    private final Papel papel;

    public UsuarioAutenticado(Long id, String email, Papel papel) {
        super(List.of(new SimpleGrantedAuthority("ROLE_" + papel.name())));
        this.id = id;
        this.email = email;
        this.papel = papel;
        setAuthenticated(true);
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public Papel getPapel() {
        return papel;
    }

    public boolean isAdmin() {
        return papel == Papel.ADMIN;
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public Object getPrincipal() {
        return email;
    }
}
