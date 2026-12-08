package br.com.servicehub.dto;

import jakarta.validation.constraints.NotNull;

/** PATCH /users/{id}/active */
public record AtivoRequest(
        @NotNull(message = "O campo 'active' é obrigatório")
        Boolean active
) {
}
