package br.com.servicehub.exception;

/** 409: requisição bem formada que viola uma regra de negócio (type business-rule). */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
