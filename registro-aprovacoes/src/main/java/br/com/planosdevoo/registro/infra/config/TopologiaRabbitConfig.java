package br.com.planosdevoo.registro.infra.config;

import br.com.planosdevoo.registro.infra.adapters.in.mensageria.TopologiaDoRegistro;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Topologia RabbitMQ do consumidor, declarada de forma idempotente pelo RabbitAdmin a cada conexão
 * (reproduzível a partir do código): exchange e fila DURÁVEIS, fila com dead-letter para a DLQ.
 */
@Configuration
public class TopologiaRabbitConfig {

    @Bean
    public TopicExchange exchangeDeAprovacoes() {
        return new TopicExchange(TopologiaDoRegistro.EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange exchangeDeMensagensMortas() {
        return new DirectExchange(TopologiaDoRegistro.DLX, true, false);
    }

    @Bean
    public Queue filaDeAprovacoes() {
        return QueueBuilder.durable(TopologiaDoRegistro.FILA)
                .deadLetterExchange(TopologiaDoRegistro.DLX)
                .deadLetterRoutingKey(TopologiaDoRegistro.DLQ)
                .build();
    }

    @Bean
    public Queue filaDeMensagensMortas() {
        return QueueBuilder.durable(TopologiaDoRegistro.DLQ).build();
    }

    @Bean
    public Binding ligacaoDasAprovacoes() {
        return BindingBuilder.bind(filaDeAprovacoes()).to(exchangeDeAprovacoes()).with(TopologiaDoRegistro.ROUTING_KEY);
    }

    @Bean
    public Binding ligacaoDasMensagensMortas() {
        return BindingBuilder.bind(filaDeMensagensMortas()).to(exchangeDeMensagensMortas()).with(TopologiaDoRegistro.DLQ);
    }
}
