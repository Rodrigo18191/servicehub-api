package br.com.servicehub.dto;

import br.com.servicehub.model.StatusOrdem;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/** PATCH /service-requests/{id}/status */
@Schema(name = "StatusRequest")
public record StatusRequest(
        @Schema(example = "ACCEPTED")
        @NotNull(message = "O status é obrigatório")
        StatusOrdem status
) {
}
