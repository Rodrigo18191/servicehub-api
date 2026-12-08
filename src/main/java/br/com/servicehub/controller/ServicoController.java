package br.com.servicehub.controller;

import br.com.servicehub.dto.AvaliacaoResponse;
import br.com.servicehub.dto.PaginaResponse;
import br.com.servicehub.dto.ServicoRequest;
import br.com.servicehub.dto.ServicoResponse;
import br.com.servicehub.dto.ServicoUpdateRequest;
import br.com.servicehub.model.CategoriaServico;
import br.com.servicehub.security.UsuarioLogado;
import br.com.servicehub.service.AvaliacaoService;
import br.com.servicehub.service.ServicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;

/**
 * Camada HTTP do catálogo de serviços: recebe, valida o formato (@Valid), delega ao service
 * e devolve o status. Sem regra de negócio aqui.
 */
@RestController
@RequestMapping("/api/v1/services")
@Tag(name = "Serviços", description = "Catálogo de serviços publicados pelos prestadores")
public class ServicoController {

    private final ServicoService service;
    private final AvaliacaoService avaliacaoService;

    public ServicoController(ServicoService service, AvaliacaoService avaliacaoService) {
        this.service = service;
        this.avaliacaoService = avaliacaoService;
    }

    @GetMapping
    @SecurityRequirements
    @Operation(summary = "Listar serviços ativos", description = "Público. Filtros opcionais e paginação.")
    public PaginaResponse<ServicoResponse> listar(
            @RequestParam(name = "category", required = false) CategoriaServico category,
            @RequestParam(name = "providerId", required = false) Long providerId,
            @RequestParam(name = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice,
            @Parameter(description = "Busca no título, sem diferenciar maiúsculas")
            @RequestParam(name = "q", required = false) String q,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pagina) {
        return service.listar(category, providerId, minPrice, maxPrice, q, pagina);
    }

    @GetMapping("/{id}")
    @SecurityRequirements
    @Operation(summary = "Buscar serviço", description = "Inativo: 404 para o público, visível ao dono e ao ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Serviço encontrado"),
            @ApiResponse(responseCode = "404", description = "Serviço inexistente ou inativo")
    })
    public ServicoResponse buscar(@PathVariable("id") Long id) {
        return service.buscar(id, UsuarioLogado.opcional());
    }

    @PostMapping
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Publicar serviço (PROVIDER)", description = "O prestador é o usuário do token.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Serviço criado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Sem token"),
            @ApiResponse(responseCode = "403", description = "Usuário não é PROVIDER")
    })
    public ResponseEntity<ServicoResponse> criar(@Valid @RequestBody ServicoRequest dados) {
        ServicoResponse criado = service.criar(dados, UsuarioLogado.atual());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar serviço (dono ou ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Serviço atualizado"),
            @ApiResponse(responseCode = "403", description = "Não é o dono"),
            @ApiResponse(responseCode = "404", description = "Serviço não encontrado"),
            @ApiResponse(responseCode = "409", description = "Desativação com ordens em andamento")
    })
    public ServicoResponse atualizar(@PathVariable("id") Long id, @Valid @RequestBody ServicoUpdateRequest dados) {
        return service.atualizar(id, dados, UsuarioLogado.atual());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir serviço (dono ou ADMIN)", description = "Exclusão lógica (active = false).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Serviço desativado"),
            @ApiResponse(responseCode = "403", description = "Não é o dono"),
            @ApiResponse(responseCode = "404", description = "Serviço não encontrado"),
            @ApiResponse(responseCode = "409", description = "Serviço com ordens em andamento")
    })
    public ResponseEntity<Void> excluir(@PathVariable("id") Long id) {
        service.excluir(id, UsuarioLogado.atual());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/reviews")
    @SecurityRequirements
    @Operation(summary = "Avaliações do serviço", description = "Público, paginado.")
    public PaginaResponse<AvaliacaoResponse> avaliacoes(
            @PathVariable("id") Long id,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pagina) {
        return avaliacaoService.doServico(id, UsuarioLogado.opcional(), pagina);
    }
}
