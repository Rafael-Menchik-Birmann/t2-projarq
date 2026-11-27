package br.com.planosdevoo.aplicacao;

import br.com.planosdevoo.aplicacao.dto.ValidacaoDTO;

/** A aprovação foi recusada porque o plano viola regras (HTTP 422). Nenhuma reserva permanece. */
public class PlanoInvalidoException extends RuntimeException {

    private final transient ValidacaoDTO validacao;

    public PlanoInvalidoException(ValidacaoDTO validacao) {
        super("O plano " + validacao.planoId() + " não pode ser aprovado: " + validacao.violacoes().size()
                + " regra(s) violada(s). O plano continua EM_EDICAO e nenhuma reserva foi efetivada.");
        this.validacao = validacao;
    }

    public ValidacaoDTO getValidacao() {
        return validacao;
    }
}
