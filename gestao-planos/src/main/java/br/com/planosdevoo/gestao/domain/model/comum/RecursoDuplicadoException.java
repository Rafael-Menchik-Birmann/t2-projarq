package br.com.planosdevoo.gestao.domain.model.comum;

/** Tentativa de cadastrar um identificador que já existe. */
public class RecursoDuplicadoException extends RuntimeException {
    public RecursoDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
