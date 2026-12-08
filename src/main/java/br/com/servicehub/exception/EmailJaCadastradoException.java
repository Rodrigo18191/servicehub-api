package br.com.servicehub.exception;

/** 409: já existe conta com este e-mail (RN01). */
public class EmailJaCadastradoException extends RuntimeException {

    public EmailJaCadastradoException(String email) {
        super("Já existe uma conta com o e-mail " + email + ".");
    }
}
