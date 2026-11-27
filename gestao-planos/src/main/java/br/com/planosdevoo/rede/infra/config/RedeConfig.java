package br.com.planosdevoo.rede.infra.config;

import br.com.planosdevoo.rede.domain.ports.in.usecases.impl.ServicoRede;
import br.com.planosdevoo.rede.domain.ports.out.repositories.RepositorioAeroportos;
import br.com.planosdevoo.rede.domain.ports.out.repositories.RepositorioAerovias;
import br.com.planosdevoo.rede.domain.ports.out.repositories.UnidadeDeTrabalho;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Liga as portas de saída do cadastro às implementações de infraestrutura e expõe os casos de uso. */
@Configuration
public class RedeConfig {

    @Bean
    public ServicoRede servicoRede(RepositorioAeroportos aeroportos, RepositorioAerovias aerovias,
                                   UnidadeDeTrabalho unidadeDeTrabalhoRede) {
        return new ServicoRede(aeroportos, aerovias, unidadeDeTrabalhoRede);
    }
}
