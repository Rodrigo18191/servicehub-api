package br.com.servicehub.controller;

import br.com.servicehub.dto.AtivoRequest;
import br.com.servicehub.dto.PaginaResponse;
import br.com.servicehub.dto.PapelRequest;
import br.com.servicehub.dto.UsuarioResponse;
import br.com.servicehub.dto.UsuarioUpdateRequest;
import br.com.servicehub.security.UsuarioLogado;
import br.com.servicehub.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Usuários", description = "Perfil e gestão de usuários")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar usuários (ADMIN)")
    public PaginaResponse<UsuarioResponse> listar(
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pagina) {
        return service.listar(pagina);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuário (o próprio ou ADMIN)")
    public UsuarioResponse buscar(@PathVariable("id") Long id) {
        return service.buscar(id, UsuarioLogado.atual());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar perfil (o próprio ou ADMIN)", description = "Altera só nome, telefone, bio e avatar.")
    public UsuarioResponse atualizar(@PathVariable("id") Long id, @Valid @RequestBody UsuarioUpdateRequest dados) {
        return service.atualizar(id, dados, UsuarioLogado.atual());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Excluir usuário (ADMIN)", description = "Exclusão lógica: desativa o usuário e os serviços dele.")
    public ResponseEntity<Void> excluir(@PathVariable("id") Long id) {
        service.excluir(id, UsuarioLogado.atual());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Alterar papel (ADMIN)")
    public UsuarioResponse alterarPapel(@PathVariable("id") Long id, @Valid @RequestBody PapelRequest dados) {
        return service.alterarPapel(id, dados.role(), UsuarioLogado.atual());
    }

    @PatchMapping("/{id}/active")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Ativar ou desativar usuário (ADMIN)")
    public UsuarioResponse alterarAtivo(@PathVariable("id") Long id, @Valid @RequestBody AtivoRequest dados) {
        return service.alterarAtivo(id, dados.active(), UsuarioLogado.atual());
    }
}
