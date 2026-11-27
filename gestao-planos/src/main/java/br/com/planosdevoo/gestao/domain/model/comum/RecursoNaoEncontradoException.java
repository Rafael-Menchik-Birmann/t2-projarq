package br.com.planosdevoo.gestao.domain.model.comum;

/** Recurso identificado na operação não existe (plano, piloto, aeronave, aeroporto, aerovia...). */
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
