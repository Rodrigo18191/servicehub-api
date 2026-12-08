package br.com.servicehub.dto;

import br.com.servicehub.model.Avaliacao;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(name = "AvaliacaoResponse")
public record AvaliacaoResponse(
        Long id,
        Long requestId,
        Long serviceId,
        Long reviewerId,
        String reviewerName,
        Integer rating,
        String comment,
        LocalDateTime createdAt
) {
    public static AvaliacaoResponse from(Avaliacao a) {
        return new AvaliacaoResponse(a.getId(), a.getRequest().getId(), a.getRequest().getService().getId(),
                a.getReviewer().getId(), a.getReviewer().getFullName(), a.getRating().intValue(),
                a.getComment(), a.getCreatedAt());
    }
}
