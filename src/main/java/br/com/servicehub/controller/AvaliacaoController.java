package br.com.servicehub.controller;

import br.com.servicehub.dto.AvaliacaoResponse;
import br.com.servicehub.service.AvaliacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reviews")
@Tag(name = "Avaliações", description = "Consulta pública de avaliações")
public class AvaliacaoController {

    private final AvaliacaoService service;

    public AvaliacaoController(AvaliacaoService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    @SecurityRequirements
    @Operation(summary = "Buscar avaliação")
    public AvaliacaoResponse buscar(@PathVariable("id") Long id) {
        return service.buscar(id);
    }
}
