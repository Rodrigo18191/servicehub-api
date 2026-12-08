package br.com.servicehub.exception;

import br.com.servicehub.model.StatusOrdem;

/** 409: mudança de status fora da máquina de estados (RN08). */
public class TransicaoInvalidaException extends RuntimeException {

    public TransicaoInvalidaException(StatusOrdem de, StatusOrdem para) {
        super("Não é possível mudar de " + de + " para " + para + ".");
    }
}
