package br.com.servicehub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Metadados do Swagger (UI em /docs, especificação em /api-docs) e o botão Authorize com bearer JWT.
 */
@Configuration
public class OpenApiConfig {

    public static final String ESQUEMA_JWT = "bearerAuth";

    @Bean
    public OpenAPI serviceHubOpenAPI(@Value("${app.version:1.0.0}") String versao) {
        return new OpenAPI()
                .info(new Info()
                        .title("ServiceHub API")
                        .version(versao)
                        .description("""
                                API REST do ServiceHub: prestadores publicam serviços, clientes contratam
                                (ordens de serviço), o prestador executa e quem contratou avalia.

                                Autentique em POST /api/v1/auth/login e use o accessToken no botão **Authorize**.
                                Todos os erros seguem o formato ProblemDetail (RFC 9457).
                                """)
                        .contact(new Contact().name("Rodrigo Henrique Toniolli Oliveira")))
                .components(new Components().addSecuritySchemes(ESQUEMA_JWT, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_JWT));
    }
}
