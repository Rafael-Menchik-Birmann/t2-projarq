package br.com.planosdevoo.aplicacao;

/** Tentativa de cadastrar um identificador que já existe (HTTP 409). */
public class RecursoDuplicadoException extends RuntimeException {
    public RecursoDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
