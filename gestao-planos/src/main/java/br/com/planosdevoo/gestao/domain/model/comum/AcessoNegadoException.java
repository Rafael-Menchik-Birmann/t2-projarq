package br.com.planosdevoo.gestao.domain.model.comum;

/** O usuário não é o criador do plano e por isso não pode operar sobre ele. */
public class AcessoNegadoException extends RuntimeException {
    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
