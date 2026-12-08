package br.com.servicehub.dto;

import br.com.servicehub.model.OrdemServico;
import br.com.servicehub.model.StatusOrdem;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(name = "OrdemResponse", description = "Ordem de serviço")
public record OrdemResponse(
        Long id,
        Long serviceId,
        String serviceTitle,
        Long clientId,
        String clientName,
        Long providerId,
        StatusOrdem status,
        BigDecimal totalPrice,
        LocalDateTime scheduledAt,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static OrdemResponse from(OrdemServico o) {
        return new OrdemResponse(o.getId(), o.getService().getId(), o.getService().getTitle(),
                o.getClient().getId(), o.getClient().getFullName(), o.getService().getProvider().getId(),
                o.getStatus(), o.getTotalPrice(), o.getScheduledAt(), o.getNotes(),
                o.getCreatedAt(), o.getUpdatedAt());
    }
}
