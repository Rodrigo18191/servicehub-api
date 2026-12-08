package br.com.servicehub.exception;

import java.net.URI;

/**
 * Valores do campo "type" do ProblemDetail (RFC 9457). Prefixo fixo do contrato: urn:servicehub:problem:
 */
public final class TiposProblema {

    private static final String PREFIXO = "urn:servicehub:problem:";

    public static final URI VALIDACAO = URI.create(PREFIXO + "validation-error");
    public static final URI NAO_AUTENTICADO = URI.create(PREFIXO + "unauthorized");
    public static final URI PROIBIDO = URI.create(PREFIXO + "forbidden");
    public static final URI NAO_ENCONTRADO = URI.create(PREFIXO + "not-found");
    public static final URI EMAIL_JA_EXISTE = URI.create(PREFIXO + "email-already-exists");
    public static final URI REGRA_NEGOCIO = URI.create(PREFIXO + "business-rule");
    public static final URI TRANSICAO_INVALIDA = URI.create(PREFIXO + "invalid-transition");
    public static final URI METODO_NAO_SUPORTADO = URI.create(PREFIXO + "method-not-allowed");
    public static final URI MIDIA_NAO_SUPORTADA = URI.create(PREFIXO + "unsupported-media-type");
    public static final URI ERRO_INTERNO = URI.create(PREFIXO + "internal-error");

    private TiposProblema() {
    }
}
