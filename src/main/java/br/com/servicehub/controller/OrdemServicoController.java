package br.com.servicehub.controller;

import br.com.servicehub.dto.AvaliacaoRequest;
import br.com.servicehub.dto.AvaliacaoResponse;
import br.com.servicehub.dto.OrdemRequest;
import br.com.servicehub.dto.OrdemResponse;
import br.com.servicehub.dto.PaginaResponse;
import br.com.servicehub.dto.StatusRequest;
import br.com.servicehub.model.StatusOrdem;
import br.com.servicehub.security.UsuarioLogado;
import br.com.servicehub.service.OrdemServicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/service-requests")
@Tag(name = "Ordens de serviço", description = "Contratação, ciclo de vida e avaliação")
public class OrdemServicoController {

    private final OrdemServicoService service;

    public OrdemServicoController(OrdemServicoService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENT', 'PROVIDER')")
    @Operation(summary = "Contratar serviço", description = "Abre uma ordem PENDING com o preço atual do serviço.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ordem criada (PENDING)"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "403", description = "ADMIN não abre ordens"),
            @ApiResponse(responseCode = "404", description = "Serviço não encontrado"),
            @ApiResponse(responseCode = "409", description = "Serviço inativo ou do próprio usuário")
    })
    public ResponseEntity<OrdemResponse> criar(@Valid @RequestBody OrdemRequest dados) {
        OrdemResponse criada = service.criar(dados, UsuarioLogado.atual());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @GetMapping
    @Operation(summary = "Minhas ordens", description = "Só as ordens em que o usuário participa (ADMIN vê todas).")
    public PaginaResponse<OrdemResponse> listar(
            @RequestParam(name = "status", required = false) StatusOrdem status,
            @Parameter(description = "client = ordens que abri; provider = ordens dos meus serviços")
            @RequestParam(name = "role", required = false) String role,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pagina) {
        return service.listar(UsuarioLogado.atual(), status, role, pagina);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar ordem", description = "Cliente da ordem, prestador do serviço ou ADMIN.")
    public OrdemResponse buscar(@PathVariable("id") Long id) {
        return service.buscar(id, UsuarioLogado.atual());
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Mudar status da ordem",
            description = "PENDING→ACCEPTED→IN_PROGRESS→COMPLETED (prestador); cancelar enquanto não iniciada.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status alterado"),
            @ApiResponse(responseCode = "403", description = "Sem permissão para esta transição"),
            @ApiResponse(responseCode = "404", description = "Ordem não encontrada"),
            @ApiResponse(responseCode = "409", description = "Transição inválida")
    })
    public OrdemResponse alterarStatus(@PathVariable("id") Long id, @Valid @RequestBody StatusRequest dados) {
        return service.alterarStatus(id, dados.status(), UsuarioLogado.atual());
    }

    @PostMapping("/{id}/reviews")
    @Operation(summary = "Avaliar ordem concluída", description = "Só quem abriu a ordem, uma única vez.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Avaliação criada"),
            @ApiResponse(responseCode = "403", description = "Não é quem abriu a ordem"),
            @ApiResponse(responseCode = "404", description = "Ordem não encontrada"),
            @ApiResponse(responseCode = "409", description = "Ordem não concluída ou já avaliada")
    })
    public ResponseEntity<AvaliacaoResponse> avaliar(@PathVariable("id") Long id,
                                                     @Valid @RequestBody AvaliacaoRequest dados) {
        AvaliacaoResponse criada = service.avaliar(id, dados, UsuarioLogado.atual());
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/reviews/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(location).body(criada);
    }
}
