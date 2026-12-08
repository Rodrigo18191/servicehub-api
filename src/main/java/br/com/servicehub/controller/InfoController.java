package br.com.servicehub.controller;

import br.com.servicehub.dto.InfoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/info")
@Tag(name = "Status", description = "Situação da API")
public class InfoController {

    private final String versao;

    public InfoController(@Value("${app.version:1.0.0}") String versao) {
        this.versao = versao;
    }

    @GetMapping
    @SecurityRequirements
    @Operation(summary = "API no ar", description = "Rota pública usada para conferir se a API está respondendo.")
    public InfoResponse info() {
        return new InfoResponse("OK", versao, "ServiceHub API no ar");
    }
}
