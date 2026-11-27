package br.com.planosdevoo.dominio.comum;

/**
 * Operação incompatível com a situação atual de um objeto do domínio
 * (ex.: alterar um plano aprovado, cancelar um voo já executado).
 */
public class OperacaoNaoPermitidaException extends RuntimeException {
    public OperacaoNaoPermitidaException(String mensagem) {
        super(mensagem);
    }
}
