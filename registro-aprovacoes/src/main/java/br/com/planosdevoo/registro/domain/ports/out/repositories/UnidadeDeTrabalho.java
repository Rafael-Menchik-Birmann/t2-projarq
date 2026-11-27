package br.com.planosdevoo.registro.domain.ports.out.repositories;

import java.util.function.Supplier;

/** Porta de saída: fronteira transacional (confirmada ao terminar sem exceção, desfeita caso contrário). */
public interface UnidadeDeTrabalho {

    <T> T executar(Supplier<T> operacao);

    <T> T consultar(Supplier<T> consulta);
}
