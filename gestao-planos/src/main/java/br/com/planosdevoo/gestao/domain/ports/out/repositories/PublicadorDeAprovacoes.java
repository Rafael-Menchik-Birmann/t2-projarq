package br.com.planosdevoo.gestao.domain.ports.out.repositories;

import br.com.planosdevoo.gestao.domain.model.eventos.AprovacaoEfetivada;
import br.com.planosdevoo.gestao.domain.model.eventos.SituacaoDePublicacao;

import java.util.List;

/**
 * Porta de saída: comunica que uma aprovação foi efetivada.
 * <p>
 * {@link #registrar} é chamado DENTRO da unidade de trabalho da aprovação: a implementação registra a
 * intenção de envio junto com a aprovação (outbox transacional), para que uma aprovação confirmada nunca
 * seja esquecida. É idempotente pelo {@code eventoId}: registrar o mesmo evento de novo não tem efeito.
 */
public interface PublicadorDeAprovacoes {

    void registrar(AprovacaoEfetivada evento);

    /** Pede que o evento seja enviado novamente (recuperação manual / demonstração de reentrega). */
    void solicitarReenvio(AprovacaoEfetivada evento);

    /** Diagnóstico: situação de cada comunicação registrada. */
    List<SituacaoDePublicacao> situacoes();
}
