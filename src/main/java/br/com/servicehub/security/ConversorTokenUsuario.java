package br.com.servicehub.security;

import br.com.servicehub.model.Usuario;
import br.com.servicehub.repository.UsuarioRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/**
 * Transforma o JWT já validado (assinatura e expiração) no UsuarioAutenticado.
 * Consulta o banco a cada requisição: usuário desativado perde o acesso na hora,
 * mesmo com um token ainda dentro da validade (RN11). O papel também vem do banco,
 * então uma troca de papel feita pelo ADMIN vale imediatamente.
 */
@Component
public class ConversorTokenUsuario implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UsuarioRepository usuarios;

    public ConversorTokenUsuario(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Object uid = jwt.getClaim(TokenService.CLAIM_ID);
        if (!(uid instanceof Number numero)) {
            throw new BadCredentialsException("Token sem identificação do usuário");
        }
        Usuario usuario = usuarios.findById(numero.longValue())
                .filter(Usuario::isAtivo)
                .orElseThrow(() -> new DisabledException("Usuário inexistente ou desativado"));
        return new UsuarioAutenticado(usuario.getId(), usuario.getEmail(), usuario.getRole());
    }
}
