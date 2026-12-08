package br.com.servicehub.dto;

import br.com.servicehub.model.Papel;
import jakarta.validation.constraints.NotNull;

/** PATCH /users/{id}/role */
public record PapelRequest(
        @NotNull(message = "O papel é obrigatório (CLIENT, PROVIDER ou ADMIN)")
        Papel role
) {
}
