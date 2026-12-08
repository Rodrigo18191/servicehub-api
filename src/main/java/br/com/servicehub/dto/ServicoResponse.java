package br.com.servicehub.dto;

import br.com.servicehub.model.CategoriaServico;
import br.com.servicehub.model.Servico;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Serviço como sai da API (nunca a entidade JPA). */
@Schema(name = "ServicoResponse")
public record ServicoResponse(
        Long id,
        String title,
        String description,
        BigDecimal price,
        CategoriaServico category,
        Boolean active,
        Long providerId,
        String providerName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ServicoResponse from(Servico s) {
        return new ServicoResponse(s.getId(), s.getTitle(), s.getDescription(), s.getPrice(), s.getCategory(),
                s.getActive(), s.getProvider().getId(), s.getProvider().getFullName(),
                s.getCreatedAt(), s.getUpdatedAt());
    }
}
