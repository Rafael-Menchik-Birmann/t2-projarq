package br.com.planosdevoo.config;

import br.com.planosdevoo.dominio.ocupacao.ControleDeOcupacao;
import br.com.planosdevoo.dominio.ocupacao.RepositorioReservas;
import br.com.planosdevoo.dominio.validacao.ValidadorDePlano;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra os serviços de domínio como beans. Eles não dependem do Spring, o que os mantém
 * testáveis com objetos simples (ver testes de unidade do domínio).
 */
@Configuration
public class DominioConfig {

    @Bean
    public ControleDeOcupacao controleDeOcupacao(RepositorioReservas repositorioReservas) {
        return new ControleDeOcupacao(repositorioReservas);
    }

    @Bean
    public ValidadorDePlano validadorDePlano(ControleDeOcupacao controleDeOcupacao) {
        return new ValidadorDePlano(controleDeOcupacao);
    }
}
