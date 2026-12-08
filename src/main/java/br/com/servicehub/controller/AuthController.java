package br.com.servicehub.controller;

import br.com.servicehub.dto.CadastroRequest;
import br.com.servicehub.dto.LoginRequest;
import br.com.servicehub.dto.TokenResponse;
import br.com.servicehub.dto.UsuarioResponse;
import br.com.servicehub.security.UsuarioLogado;
import br.com.servicehub.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticação", description = "Cadastro, login e usuário atual")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/register")
    @SecurityRequirements
    @Operation(summary = "Cadastrar usuário", description = "Cria uma conta CLIENT ou PROVIDER. ADMIN não é aceito.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuário criado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos (ou papel ADMIN)"),
            @ApiResponse(responseCode = "409", description = "E-mail já cadastrado")
    })
    public ResponseEntity<UsuarioResponse> cadastrar(@Valid @RequestBody CadastroRequest dados) {
        UsuarioResponse criado = service.cadastrar(dados);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/users/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Login", description = "Devolve o JWT (validade de 24 h) para usar em Authorization: Bearer.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login realizado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Credenciais inválidas ou conta desativada")
    })
    public TokenResponse login(@Valid @RequestBody LoginRequest dados) {
        return service.login(dados);
    }

    @GetMapping("/me")
    @Operation(summary = "Usuário atual", description = "Dados do dono do token.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário autenticado"),
            @ApiResponse(responseCode = "401", description = "Sem token ou token inválido")
    })
    public UsuarioResponse eu() {
        return service.eu(UsuarioLogado.atual());
    }
}
