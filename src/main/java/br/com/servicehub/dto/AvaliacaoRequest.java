package br.com.servicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** POST /service-requests/{id}/reviews */
@Schema(name = "AvaliacaoRequest")
public record AvaliacaoRequest(
        @Schema(example = "5")
        @NotNull(message = "A nota é obrigatória")
        @Min(value = 1, message = "A nota deve ser de 1 a 5")
        @Max(value = 5, message = "A nota deve ser de 1 a 5")
        Integer rating,

        @Schema(example = "Pontual e caprichosa.")
        @Size(max = 1000, message = "O comentário deve ter no máximo 1000 caracteres")
        String comment
) {
}
