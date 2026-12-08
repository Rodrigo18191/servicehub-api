package br.com.servicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Resposta do login: o token vai no header Authorization: Bearer ... */
@Schema(name = "TokenResponse")
public record TokenResponse(
        @Schema(example = "eyJhbGciOiJIUzI1NiJ9...") String accessToken,
        @Schema(example = "Bearer") String tokenType,
        @Schema(example = "86400", description = "Validade em segundos") long expiresIn
) {
}
