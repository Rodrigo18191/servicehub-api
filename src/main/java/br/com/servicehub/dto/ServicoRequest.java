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

/**
 * POST /services. Não tem providerId: o prestador é sempre o usuário do token (RN04).
 */
@Schema(name = "ServicoRequest", description = "Dados para publicar um serviço")
public record ServicoRequest(

        @Schema(example = "Instalação elétrica residencial")
        @NotBlank(message = "O título é obrigatório")
        @Size(min = 3, max = 150, message = "O título deve ter entre 3 e 150 caracteres")
        String title,

        @Schema(example = "Tomadas, disjuntores e fiação")
        @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres")
        String description,

        @Schema(example = "150.00")
        @NotNull(message = "O preço é obrigatório")
        @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
        @DecimalMax(value = "99999999.99", message = "O preço deve ser no máximo 99.999.999,99")
        @Digits(integer = 8, fraction = 2, message = "O preço deve ter no máximo 2 casas decimais")
        BigDecimal price,

        @Schema(example = "ELETRICA")
        @NotNull(message = "A categoria é obrigatória")
        CategoriaServico category
) {
}
