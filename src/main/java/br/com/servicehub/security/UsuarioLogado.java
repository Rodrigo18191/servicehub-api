package br.com.servicehub.security;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/** Acesso ao usuário da requisição atual (preenchido pelo filtro do JWT). */
public final class UsuarioLogado {

    private UsuarioLogado() {
    }

    /** Usuário autenticado; se não houver, gera 401. */
    public static UsuarioAutenticado atual() {
        return opcional().orElseThrow(() ->
                new AuthenticationCredentialsNotFoundException("Autenticação necessária"));
    }

    /** Usuário autenticado, se a requisição trouxe token (rotas públicas podem ter ou não). */
    public static Optional<UsuarioAutenticado> opcional() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth instanceof UsuarioAutenticado usuario ? Optional.of(usuario) : Optional.empty();
    }
}
