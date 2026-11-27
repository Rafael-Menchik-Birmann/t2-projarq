package br.com.planosdevoo.aplicacao;

/** Recurso identificado na requisição não existe (HTTP 404). */
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
