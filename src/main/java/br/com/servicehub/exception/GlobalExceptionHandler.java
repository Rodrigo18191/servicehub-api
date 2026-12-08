package br.com.servicehub.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converte toda exceção em ProblemDetail (RFC 9457), sempre com Content-Type application/problem+json
 * e os campos type, title, status, detail, instance e timestamp. Nunca devolve stack trace.
 *
 * Também recebe os erros do Spring Security (401/403): o ErrosSegurancaHandler repassa para cá,
 * assim existe um único formato de erro na API inteira.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final Pattern VALORES_ENUM = Pattern.compile("\\[([A-Z_, ]+)]");

    // ----------------------------- 400 -----------------------------

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> validacao(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<Map<String, String>> erros = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> Map.of("field", fe.getField(),
                        "message", fe.getDefaultMessage() == null ? "valor inválido" : fe.getDefaultMessage()))
                .toList();
        ProblemDetail pd = problema(HttpStatus.BAD_REQUEST, TiposProblema.VALIDACAO, "Dados inválidos",
                "Um ou mais campos estão inválidos.", req);
        pd.setProperty("errors", erros);
        return responder(pd);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ProblemDetail> validacaoParametro(HandlerMethodValidationException ex, HttpServletRequest req) {
        return responder(problema(HttpStatus.BAD_REQUEST, TiposProblema.VALIDACAO, "Dados inválidos",
                "Um ou mais parâmetros estão inválidos.", req));
    }

    @ExceptionHandler(DadosInvalidosException.class)
    public ResponseEntity<ProblemDetail> dadosInvalidos(DadosInvalidosException ex, HttpServletRequest req) {
        ProblemDetail pd = problema(HttpStatus.BAD_REQUEST, TiposProblema.VALIDACAO, "Dados inválidos",
                ex.getMessage(), req);
        pd.setProperty("errors", List.of(Map.of("field", ex.getCampo(), "message", ex.getMessage())));
        return responder(pd);
    }

    /** JSON malformado ou enum com valor desconhecido (o detail lista os valores aceitos). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> jsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest req) {
        String detalhe = "Corpo da requisição ausente ou com JSON malformado.";
        String causa = mensagemMaisInterna(ex);
        if (causa != null && causa.contains("not one of the values accepted")) {
            Matcher m = VALORES_ENUM.matcher(causa);
            detalhe = m.find()
                    ? "Valor não aceito. Valores aceitos: " + m.group(1) + "."
                    : "Valor não aceito para um dos campos.";
        }
        return responder(problema(HttpStatus.BAD_REQUEST, TiposProblema.VALIDACAO, "Dados inválidos", detalhe, req));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> tipoParametro(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        return responder(problema(HttpStatus.BAD_REQUEST, TiposProblema.VALIDACAO, "Dados inválidos",
                "Parâmetro '" + ex.getName() + "' com valor inválido: '" + ex.getValue() + "'.", req));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ProblemDetail> parametroAusente(MissingServletRequestParameterException ex,
                                                          HttpServletRequest req) {
        return responder(problema(HttpStatus.BAD_REQUEST, TiposProblema.VALIDACAO, "Dados inválidos",
                "Parâmetro obrigatório ausente: '" + ex.getParameterName() + "'.", req));
    }

    // ----------------------------- 401 / 403 -----------------------------

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> naoAutenticado(AuthenticationException ex, HttpServletRequest req) {
        String detalhe;
        if (ex instanceof BadCredentialsException) {
            detalhe = "E-mail ou senha inválidos.";
        } else if (ex instanceof DisabledException) {
            detalhe = "Conta desativada.";
        } else if (req.getHeader("Authorization") == null) {
            detalhe = "Autenticação necessária. Envie o header Authorization: Bearer <token>.";
        } else {
            detalhe = "Token inválido ou expirado.";
        }
        return responder(problema(HttpStatus.UNAUTHORIZED, TiposProblema.NAO_AUTENTICADO, "Não autenticado",
                detalhe, req));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> proibido(AccessDeniedException ex, HttpServletRequest req) {
        String detalhe = ex.getMessage() != null && !ex.getMessage().startsWith("Access Denied")
                ? ex.getMessage()
                : "Você não tem permissão para esta operação.";
        return responder(problema(HttpStatus.FORBIDDEN, TiposProblema.PROIBIDO, "Acesso negado", detalhe, req));
    }

    // ----------------------------- 404 -----------------------------

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ProblemDetail> naoEncontrado(RecursoNaoEncontradoException ex, HttpServletRequest req) {
        return responder(problema(HttpStatus.NOT_FOUND, TiposProblema.NAO_ENCONTRADO, "Recurso não encontrado",
                ex.getMessage(), req));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ProblemDetail> rotaInexistente(NoResourceFoundException ex, HttpServletRequest req) {
        return responder(problema(HttpStatus.NOT_FOUND, TiposProblema.NAO_ENCONTRADO, "Recurso não encontrado",
                "Rota não encontrada.", req));
    }

    // ----------------------------- 405 / 415 -----------------------------

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ProblemDetail> metodo(HttpRequestMethodNotSupportedException ex, HttpServletRequest req) {
        return responder(problema(HttpStatus.METHOD_NOT_ALLOWED, TiposProblema.METODO_NAO_SUPORTADO,
                "Método não suportado", "Método " + ex.getMethod() + " não é suportado nesta rota.", req));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ProblemDetail> midia(HttpMediaTypeNotSupportedException ex, HttpServletRequest req) {
        return responder(problema(HttpStatus.UNSUPPORTED_MEDIA_TYPE, TiposProblema.MIDIA_NAO_SUPORTADA,
                "Content-Type não suportado", "Envie o corpo como application/json.", req));
    }

    // ----------------------------- 409 -----------------------------

    @ExceptionHandler(EmailJaCadastradoException.class)
    public ResponseEntity<ProblemDetail> emailRepetido(EmailJaCadastradoException ex, HttpServletRequest req) {
        return responder(problema(HttpStatus.CONFLICT, TiposProblema.EMAIL_JA_EXISTE, "E-mail já cadastrado",
                ex.getMessage(), req));
    }

    @ExceptionHandler(TransicaoInvalidaException.class)
    public ResponseEntity<ProblemDetail> transicao(TransicaoInvalidaException ex, HttpServletRequest req) {
        return responder(problema(HttpStatus.CONFLICT, TiposProblema.TRANSICAO_INVALIDA,
                "Transição de status inválida", ex.getMessage(), req));
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ProblemDetail> regraNegocio(RegraNegocioException ex, HttpServletRequest req) {
        return responder(problema(HttpStatus.CONFLICT, TiposProblema.REGRA_NEGOCIO, "Regra de negócio violada",
                ex.getMessage(), req));
    }

    /** UNIQUE ou CHECK do banco (ex.: duas avaliações simultâneas da mesma ordem). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> integridade(DataIntegrityViolationException ex, HttpServletRequest req) {
        return responder(problema(HttpStatus.CONFLICT, TiposProblema.REGRA_NEGOCIO, "Regra de negócio violada",
                "A operação viola uma restrição do banco de dados (ex.: registro duplicado).", req));
    }

    // ----------------------------- 500 -----------------------------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> inesperado(Exception ex, HttpServletRequest req) {
        // ?sort= com campo inexistente: o Spring Data lança PropertyReferenceException (pacote muda entre versões)
        if ("PropertyReferenceException".equals(ex.getClass().getSimpleName())) {
            return responder(problema(HttpStatus.BAD_REQUEST, TiposProblema.VALIDACAO, "Dados inválidos",
                    "Campo de ordenação inválido. " + ex.getMessage(), req));
        }
        log.error("Erro inesperado em {} {}", req.getMethod(), req.getRequestURI(), ex);
        return responder(problema(HttpStatus.INTERNAL_SERVER_ERROR, TiposProblema.ERRO_INTERNO, "Erro interno",
                "Erro inesperado. Informe o X-Request-Id desta resposta ao suporte.", req));
    }

    // ----------------------------- auxiliares -----------------------------

    private ProblemDetail problema(HttpStatus status, URI tipo, String titulo, String detalhe,
                                   HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detalhe);
        pd.setType(tipo);
        pd.setTitle(titulo);
        pd.setInstance(URI.create(req.getRequestURI()));
        pd.setProperty("timestamp", Instant.now().toString());
        return pd;
    }

    /** Content-Type fixo: a bancada confere application/problem+json mesmo pedindo Accept: application/json. */
    private ResponseEntity<ProblemDetail> responder(ProblemDetail pd) {
        return ResponseEntity.status(pd.getStatus())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(pd);
    }

    private static String mensagemMaisInterna(Throwable ex) {
        Throwable atual = ex;
        while (atual.getCause() != null && atual.getCause() != atual) {
            atual = atual.getCause();
        }
        return atual.getMessage();
    }
}
