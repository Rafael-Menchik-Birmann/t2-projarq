package br.com.planosdevoo.gestao.domain.ports.out.repositories;

import java.util.function.Supplier;

/**
 * Porta de saída: fronteira transacional de um caso de uso. Tudo o que for gravado dentro de
 * {@link #executar} é confirmado junto, ou desfeito junto se uma exceção for lançada.
 * Mantém o domínio livre de anotações de framework (ex.: {@code @Transactional}).
 */
public interface UnidadeDeTrabalho {

    <T> T executar(Supplier<T> operacao);

    /** Unidade de trabalho somente leitura (nenhuma alteração é gravada). */
    <T> T consultar(Supplier<T> consulta);
}
