package br.com.servicehub.exception;

/** 404: o recurso não existe (ou não é visível para quem pediu). */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
