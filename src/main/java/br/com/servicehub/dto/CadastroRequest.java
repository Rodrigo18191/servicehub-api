package br.com.servicehub.dto;

import br.com.servicehub.model.Papel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** POST /auth/register. Sem id, sem active: quem define é a API. */
@Schema(name = "CadastroRequest", description = "Dados para criar uma conta")
public record CadastroRequest(

        @Schema(example = "Maria Silva")
        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
        String fullName,

        @Schema(example = "maria.silva@email.com")
        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres")
        String email,

        @Schema(example = "Senha123", description = "8 a 72 caracteres, ao menos uma maiúscula e um número")
        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres")
        @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d).+$",
                message = "A senha deve ter ao menos uma letra maiúscula e um número")
        String password,

        @Schema(example = "PROVIDER", description = "CLIENT ou PROVIDER")
        @NotNull(message = "O papel é obrigatório (CLIENT ou PROVIDER)")
        Papel role
) {
}
