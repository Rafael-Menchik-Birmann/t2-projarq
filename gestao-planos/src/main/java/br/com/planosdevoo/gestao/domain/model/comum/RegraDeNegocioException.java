package br.com.planosdevoo.gestao.domain.model.comum;

/** Violação de uma regra de negócio ou de um invariante do domínio. */
public class RegraDeNegocioException extends RuntimeException {
    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
