package br.com.planosdevoo.gestao.infra.adapters.out.persistence;

import br.com.planosdevoo.gestao.domain.ports.out.repositories.UnidadeDeTrabalho;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

/**
 * Implementa a porta {@link UnidadeDeTrabalho} com transações do Spring: commit se a operação termina,
 * rollback se lança exceção. É o que torna a aprovação integral sem anotações no domínio.
 */
@Component
public class UnidadeDeTrabalhoSpring implements UnidadeDeTrabalho {

    private final TransactionTemplate escrita;
    private final TransactionTemplate leitura;

    public UnidadeDeTrabalhoSpring(PlatformTransactionManager transacoes) {
        this.escrita = new TransactionTemplate(transacoes);
        this.leitura = new TransactionTemplate(transacoes);
        this.leitura.setReadOnly(true);
    }

    @Override
    public <T> T executar(Supplier<T> operacao) {
        return escrita.execute(status -> operacao.get());
    }

    @Override
    public <T> T consultar(Supplier<T> consulta) {
        return leitura.execute(status -> consulta.get());
    }
}
