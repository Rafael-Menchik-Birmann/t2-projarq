package br.com.planosdevoo.gestao.domain.ports.out.repositories;

import br.com.planosdevoo.gestao.domain.model.eventos.AprovacaoEfetivada;

/**
 * Porta de saída: comunica que uma aprovação foi efetivada.
 * <p>
 * É chamada DENTRO da unidade de trabalho da aprovação: a implementação deve registrar a intenção
 * de envio junto com a aprovação (ex.: outbox transacional), para que uma aprovação confirmada nunca
 * seja esquecida. Deve ser idempotente pelo {@code eventoId}.
 */
public interface PublicadorDeAprovacoes {

    void registrar(AprovacaoEfetivada evento);
}
