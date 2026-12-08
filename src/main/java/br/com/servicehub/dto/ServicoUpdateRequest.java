package br.com.servicehub.dto;

import br.com.servicehub.model.CategoriaServico;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** PUT /services/{id}: os mesmos campos do POST mais "active" (opcional). */
@Schema(name = "ServicoUpdateRequest")
public record ServicoUpdateRequest(

        @NotBlank(message = "O título é obrigatório")
        @Size(min = 3, max = 150, message = "O título deve ter entre 3 e 150 caracteres")
        String title,

        @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres")
        String description,

        @NotNull(message = "O preço é obrigatório")
        @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
        @DecimalMax(value = "99999999.99", message = "O preço deve ser no máximo 99.999.999,99")
        @Digits(integer = 8, fraction = 2, message = "O preço deve ter no máximo 2 casas decimais")
        BigDecimal price,

        @NotNull(message = "A categoria é obrigatória")
        CategoriaServico category,

        @Schema(description = "false desativa o serviço (bloqueado se houver ordens em andamento)")
        Boolean active
) {
}
