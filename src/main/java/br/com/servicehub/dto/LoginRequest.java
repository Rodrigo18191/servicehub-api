package br.com.servicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/** POST /auth/login */
@Schema(name = "LoginRequest")
public record LoginRequest(
        @Schema(example = "maria.silva@email.com")
        @NotBlank(message = "O e-mail é obrigatório")
        String email,

        @Schema(example = "Senha123")
        @NotBlank(message = "A senha é obrigatória")
        String password
) {
}
