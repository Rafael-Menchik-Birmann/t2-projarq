package br.com.planosdevoo.gestao.domain.model.rede;

import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;

import java.util.Objects;

/**
 * Referência a uma vaga cadastrada no serviço de cadastro: aeroporto + número.
 * A EXISTÊNCIA da vaga pertence ao cadastro; a OCUPAÇÃO (reservas por slot) pertence à gestão.
 */
public record VagaRef(String aeroporto, int numero) {

    public VagaRef {
        Objects.requireNonNull(aeroporto, "aeroporto da vaga");
        if (numero < 1) {
            throw new RegraDeNegocioException("Número de vaga inválido: " + numero);
        }
    }

    @Override
    public String toString() {
        return aeroporto + "#" + numero;
    }
}
