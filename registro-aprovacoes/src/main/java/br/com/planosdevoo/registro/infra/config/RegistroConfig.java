package br.com.planosdevoo.registro.infra.config;

import br.com.planosdevoo.registro.domain.ports.in.usecases.impl.ServicoRegistro;
import br.com.planosdevoo.registro.domain.ports.out.repositories.RepositorioRegistros;
import br.com.planosdevoo.registro.domain.ports.out.repositories.UnidadeDeTrabalho;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** Liga os adaptadores às portas e expõe o caso de uso (classe pura do domínio) como bean. */
@Configuration
public class RegistroConfig {

    @Bean
    public Clock relogio() {
        return Clock.systemUTC();
    }

    @Bean
    public ServicoRegistro servicoRegistro(RepositorioRegistros registros, UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio) {
        return new ServicoRegistro(registros, unidadeDeTrabalho, relogio);
    }

    @Bean
    public OpenAPI documentacaoDoRegistro() {
        return new OpenAPI().info(new Info()
                .title("Registro de aprovações")
                .version("1.0.0")
                .description("""
                        Histórico das aprovações efetivadas, recebidas de forma assíncrona pelo RabbitMQ (fila \
                        registro.aprovacoes). Cada registro guarda a cópia integral da mensagem; a consulta não depende \
                        da gestão de planos nem do cadastro. Consistência eventual: uma aprovação recém-confirmada \
                        pode levar alguns segundos para aparecer aqui.
                        """));
    }
}
