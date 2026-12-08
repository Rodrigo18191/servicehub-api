package br.com.servicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/** POST /service-requests. Sem clientId nem status: vêm do token e da regra (PENDING). */
@Schema(name = "OrdemRequest", description = "Contratação de um serviço")
public record OrdemRequest(
        @Schema(example = "12")
        @NotNull(message = "O serviço é obrigatório")
        @Positive(message = "O id do serviço deve ser positivo")
        Long serviceId,

        @Schema(example = "2026-12-20T09:00:00")
        @Future(message = "A data agendada deve estar no futuro")
        LocalDateTime scheduledAt,

        @Schema(example = "Apartamento 302, interfone 3021")
        @Size(max = 1000, message = "As observações devem ter no máximo 1000 caracteres")
        String notes
) {
}
