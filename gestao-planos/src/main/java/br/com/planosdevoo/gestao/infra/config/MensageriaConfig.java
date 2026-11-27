package br.com.planosdevoo.gestao.infra.config;

import br.com.planosdevoo.gestao.infra.adapters.out.mensageria.TopologiaDeMensagens;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Topologia RabbitMQ do lado do produtor: declara (de forma idempotente, ao conectar) a exchange durável
 * de que a gestão é dona. A fila, a ligação e a DLQ são declaradas pelo consumidor (registro-aprovacoes).
 * Habilita o agendamento usado pelo retransmissor do outbox.
 */
@Configuration
@EnableScheduling
public class MensageriaConfig {

    @Bean
    public TopicExchange exchangeDeAprovacoes() {
        return new TopicExchange(TopologiaDeMensagens.EXCHANGE, true, false);
    }
}
