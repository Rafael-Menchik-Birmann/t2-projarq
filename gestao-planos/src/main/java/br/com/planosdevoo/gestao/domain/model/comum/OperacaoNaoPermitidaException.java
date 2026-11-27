package br.com.planosdevoo.gestao.domain.model.comum;

/** Operação incompatível com a situação atual (ex.: alterar plano aprovado, cancelar voo executado). */
public class OperacaoNaoPermitidaException extends RuntimeException {
    public OperacaoNaoPermitidaException(String mensagem) {
        super(mensagem);
    }
}
