package br.com.servicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** PUT /users/{id}: só dados de perfil. Papel e ativação têm rotas próprias (ADMIN). */
@Schema(name = "UsuarioUpdateRequest")
public record UsuarioUpdateRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
        String fullName,

        @Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres")
        String phone,

        @Size(max = 2000, message = "A bio deve ter no máximo 2000 caracteres")
        String bio,

        @Size(max = 500, message = "A URL do avatar deve ter no máximo 500 caracteres")
        String avatarUrl
) {
}
