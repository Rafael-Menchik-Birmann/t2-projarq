package br.com.planosdevoo.gestao.infra.config;

import br.com.planosdevoo.gestao.domain.model.ocupacao.ControleDeOcupacao;
import br.com.planosdevoo.gestao.domain.model.validacao.ValidadorDePlano;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.impl.ServicoAprovacao;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.impl.ServicoFrota;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.impl.ServicoOcupacao;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.impl.ServicoPlanos;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.impl.ServicoPublicacaoDeAprovacoes;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.CadastroDaRede;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.PublicadorDeAprovacoes;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioFrota;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioPlanos;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioReservas;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.UnidadeDeTrabalho;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Injeção de dependências: liga as implementações de infraestrutura (adaptadores) às portas de saída
 * e expõe os casos de uso (classes puras do domínio) como beans. Os adaptadores de entrada recebem
 * apenas as interfaces *UseCase.
 */
@Configuration
public class CasosDeUsoConfig {

    @Bean
    public ControleDeOcupacao controleDeOcupacao(RepositorioReservas reservas) {
        return new ControleDeOcupacao(reservas);
    }

    @Bean
    public ValidadorDePlano validadorDePlano(ControleDeOcupacao controleDeOcupacao, CadastroDaRede cadastroDaRede) {
        return new ValidadorDePlano(controleDeOcupacao, cadastroDaRede);
    }

    @Bean
    public ServicoFrota servicoFrota(RepositorioFrota frota, UnidadeDeTrabalho unidadeDeTrabalho) {
        return new ServicoFrota(frota, unidadeDeTrabalho);
    }

    @Bean
    public ServicoPlanos servicoPlanos(RepositorioPlanos planos, RepositorioFrota frota, CadastroDaRede cadastroDaRede,
                                       UnidadeDeTrabalho unidadeDeTrabalho) {
        return new ServicoPlanos(planos, frota, cadastroDaRede, unidadeDeTrabalho);
    }

    @Bean
    public ServicoOcupacao servicoOcupacao(ControleDeOcupacao controleDeOcupacao, CadastroDaRede cadastroDaRede,
                                           RepositorioReservas reservas, UnidadeDeTrabalho unidadeDeTrabalho) {
        return new ServicoOcupacao(controleDeOcupacao, cadastroDaRede, reservas, unidadeDeTrabalho);
    }

    @Bean
    public ServicoAprovacao servicoAprovacao(RepositorioPlanos planos, ValidadorDePlano validador,
                                             ControleDeOcupacao controleDeOcupacao, PublicadorDeAprovacoes publicador,
                                             UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio) {
        return new ServicoAprovacao(planos, validador, controleDeOcupacao, publicador, unidadeDeTrabalho, relogio);
    }

    @Bean
    public ServicoPublicacaoDeAprovacoes servicoPublicacaoDeAprovacoes(RepositorioPlanos planos,
                                                                       PublicadorDeAprovacoes publicador,
                                                                       UnidadeDeTrabalho unidadeDeTrabalho) {
        return new ServicoPublicacaoDeAprovacoes(planos, publicador, unidadeDeTrabalho);
    }
}
