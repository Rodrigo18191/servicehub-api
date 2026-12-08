package br.com.servicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** GET /info: usado pela bancada e pelo professor para saber se a API está no ar. */
@Schema(name = "InfoResponse")
public record InfoResponse(
        @Schema(example = "OK") String status,
        @Schema(example = "1.0.0") String version,
        @Schema(example = "ServiceHub API no ar") String message
) {
}
