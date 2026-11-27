package br.com.planosdevoo.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Rotas explícitas do gateway. O destino é sempre um NOME LÓGICO (lb://...) resolvido pela descoberta no
 * Eureka, com balanceamento entre as instâncias registradas. Cada rota tem um circuit breaker cujo fallback
 * devolve 503 em formato RFC 7807 quando o destino não está disponível.
 * <p>
 * ETAPA 3: o cadastro da rede passou a ser o microsserviço cadastro-rede; os caminhos externos não mudaram.
 */
@Configuration
public class RotasConfig {

    @Bean
    public RouteLocator rotas(RouteLocatorBuilder rotas) {
        return rotas.routes()
                // gestão de planos, frota e ocupação
                .route("gestao-planos", r -> r
                        .path("/api/planos/**", "/api/pilotos/**", "/api/aeronaves/**", "/api/ocupacao/**")
                        .filters(f -> f.circuitBreaker(c -> c.setName("gestao-planos")
                                .setFallbackUri("forward:/fallback/gestao-planos")))
                        .uri("lb://gestao-planos"))
                // cadastro da rede: microsserviço próprio desde a etapa 3 (mesmos caminhos externos)
                .route("cadastro-rede", r -> r
                        .path("/api/aeroportos/**", "/api/aerovias/**")
                        .filters(f -> f.circuitBreaker(c -> c.setName("cadastro-rede")
                                .setFallbackUri("forward:/fallback/cadastro-rede")))
                        .uri("lb://cadastro-rede"))
                // documentação OpenAPI da gestão: /docs/gestao/swagger-ui.html → /swagger-ui.html (adaptação de caminho)
                .route("docs-gestao", r -> r
                        .path("/docs/gestao/**")
                        .filters(f -> f.stripPrefix(2))
                        .uri("lb://gestao-planos"))
                .route("docs-cadastro", r -> r
                        .path("/docs/cadastro/**")
                        .filters(f -> f.stripPrefix(2))
                        .uri("lb://cadastro-rede"))
                .build();
    }
}
