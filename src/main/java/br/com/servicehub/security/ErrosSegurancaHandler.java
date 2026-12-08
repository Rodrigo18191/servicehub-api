package br.com.servicehub.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

/**
 * Os erros 401/403 do Spring Security acontecem nos filtros, antes do controller, então o
 * @RestControllerAdvice não os vê sozinho. Este handler repassa a exceção para o mesmo
 * mecanismo do Spring MVC: o GlobalExceptionHandler monta o ProblemDetail, igual aos outros erros.
 */
@Component
public class ErrosSegurancaHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final HandlerExceptionResolver resolver;

    public ErrosSegurancaHandler(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.resolver = resolver;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException ex) throws IOException {
        if (resolver.resolveException(request, response, null, ex) == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
        }
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException ex) throws IOException {
        if (resolver.resolveException(request, response, null, ex) == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }
}
