package br.com.planosdevoo.gestao.infra.config;

import br.com.planosdevoo.gestao.domain.ports.out.repositories.CadastroDaRede;
import br.com.planosdevoo.gestao.infra.adapters.out.rede.CadastroDaRedeHttp;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Liga a porta {@link CadastroDaRede} ao cliente HTTP do microsserviço de cadastro.
 * O builder é {@code @LoadBalanced}: "http://cadastro-rede" é um nome lógico resolvido pelo Eureka.
 */
@Configuration
public class CadastroDaRedeConfig {

    @Bean
    @LoadBalanced
    public RestClient.Builder restClientBalanceado() {
        return RestClient.builder();
    }

    @Bean
    public CadastroDaRede cadastroDaRede(@LoadBalanced RestClient.Builder builder,
                                         @Value("${app.cadastro.url:http://cadastro-rede}") String url,
                                         @Value("${app.cadastro.timeout-conexao:2s}") Duration timeoutConexao,
                                         @Value("${app.cadastro.timeout-leitura:3s}") Duration timeoutLeitura) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(timeoutConexao);
        fabrica.setReadTimeout(timeoutLeitura);
        return new CadastroDaRedeHttp(builder.baseUrl(url).requestFactory(fabrica).build());
    }
}
