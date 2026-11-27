package br.com.planosdevoo.rede.domain.model.excecoes;

/** Identificador já cadastrado: registros existentes nunca são substituídos. */
public class RecursoDuplicadoException extends RuntimeException {
    public RecursoDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
