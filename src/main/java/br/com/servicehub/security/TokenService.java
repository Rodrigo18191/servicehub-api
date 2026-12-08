package br.com.servicehub.security;

import br.com.servicehub.dto.TokenResponse;
import br.com.servicehub.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * Emite o JWT do login: HS256, validade de 24 h, claims sub (e-mail), uid (id), roles, iat, exp.
 */
@Service
public class TokenService {

    public static final String CLAIM_ID = "uid";

    private final JwtEncoder encoder;
    private final long validadeSegundos;

    public TokenService(JwtEncoder encoder, @Value("${app.jwt.expiration-seconds:86400}") long validadeSegundos) {
        this.encoder = encoder;
        this.validadeSegundos = validadeSegundos;
    }

    public TokenResponse gerar(Usuario usuario) {
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(usuario.getEmail())
                .claim(CLAIM_ID, usuario.getId())
                .claim("roles", List.of(usuario.getRole().name()))
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(validadeSegundos))
                .build();
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();
        return new TokenResponse(token, "Bearer", validadeSegundos);
    }
}
