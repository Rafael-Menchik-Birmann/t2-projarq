package br.com.planosdevoo.registro.infra.adapters.out.persistence;

import br.com.planosdevoo.registro.domain.ports.out.repositories.UnidadeDeTrabalho;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

/** Implementa a unidade de trabalho do registro com transações do Spring (fora do domínio). */
@Component
public class UnidadeDeTrabalhoRegistroSpring implements UnidadeDeTrabalho {

    private final TransactionTemplate escrita;
    private final TransactionTemplate leitura;

    public UnidadeDeTrabalhoRegistroSpring(PlatformTransactionManager transacoes) {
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
