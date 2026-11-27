package br.com.planosdevoo.gestao.domain.model.comum;

import br.com.planosdevoo.gestao.domain.model.validacao.ResultadoValidacao;

/** A aprovação foi recusada porque o plano viola regras. O plano continua EM_EDICAO, sem reservas. */
public class PlanoInvalidoException extends RuntimeException {

    private final transient ResultadoValidacao resultado;

    public PlanoInvalidoException(ResultadoValidacao resultado) {
        super("O plano " + resultado.planoId() + " não pode ser aprovado: " + resultado.violacoes().size()
                + " regra(s) violada(s). O plano continua EM_EDICAO e nenhuma reserva foi efetivada.");
        this.resultado = resultado;
    }

    public ResultadoValidacao getResultado() {
        return resultado;
    }
}
