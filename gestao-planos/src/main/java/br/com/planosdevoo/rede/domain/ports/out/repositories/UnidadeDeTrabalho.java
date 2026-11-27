package br.com.planosdevoo.rede.domain.ports.out.repositories;

import java.util.function.Supplier;

/** Fronteira transacional dos casos de uso do cadastro (mantém o domínio sem anotações de framework). */
public interface UnidadeDeTrabalho {

    <T> T executar(Supplier<T> operacao);

    <T> T consultar(Supplier<T> consulta);
}
