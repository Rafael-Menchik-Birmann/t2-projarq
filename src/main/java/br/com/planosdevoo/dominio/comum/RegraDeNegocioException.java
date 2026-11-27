package br.com.planosdevoo.dominio.comum;

/**
 * Violação de uma regra de negócio ou de um invariante do domínio
 * (ex.: altitude fora da faixa, vaga que não pertence ao aeroporto).
 */
public class RegraDeNegocioException extends RuntimeException {
    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
