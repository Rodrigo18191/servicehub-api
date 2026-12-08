package br.com.servicehub.exception;

/**
 * 400 lançado pela camada de serviço, para regras de formato que o Bean Validation
 * não consegue expressar sozinho (ex.: papel ADMIN no cadastro).
 */
public class DadosInvalidosException extends RuntimeException {

    private final String campo;

    public DadosInvalidosException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
