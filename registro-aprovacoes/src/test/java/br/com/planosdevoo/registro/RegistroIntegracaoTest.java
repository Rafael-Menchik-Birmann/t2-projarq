package br.com.planosdevoo.registro;

import br.com.planosdevoo.registro.infra.adapters.in.mensageria.TopologiaDoRegistro;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.nio.charset.StandardCharsets;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Consumidor real: PostgreSQL e RabbitMQ em contêineres. Publica a mesma mensagem várias vezes (reenvio),
 * confere que há um único registro, e que mensagem fora do contrato vai para a DLQ sem ser registrada.
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(properties = {"eureka.client.enabled=false", "spring.rabbitmq.listener.simple.retry.max-attempts=2"})
@AutoConfigureMockMvc
class RegistroIntegracaoTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Container
    @ServiceConnection
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:3.13-management-alpine");

    @Autowired
    RabbitTemplate template;
    @Autowired
    AmqpAdmin admin;
    @Autowired
    MockMvc mvc;

    private void publicar(String corpo, String id) {
        Message m = MessageBuilder.withBody(corpo.getBytes(StandardCharsets.UTF_8))
                .setContentType("application/json").setMessageId(id)
                .setDeliveryMode(MessageDeliveryMode.PERSISTENT).build();
        template.send(TopologiaDoRegistro.EXCHANGE, TopologiaDoRegistro.ROUTING_KEY, m);
    }

    private int naFila(String fila) {
        Properties p = admin.getQueueProperties(fila);
        return p == null ? -1 : ((Number) p.get(RabbitAdmin.QUEUE_MESSAGE_COUNT)).intValue();
    }

    private static void aguardar(java.util.function.BooleanSupplier condicao) throws InterruptedException {
        for (int i = 0; i < 100 && !condicao.getAsBoolean(); i++) {
            Thread.sleep(200);
        }
    }

    @Test
    void reenvioNaoDuplica_eMensagemInvalidaVaiParaDLQ() throws Exception {
        String evento = TradutorDaMensagemTest.EXEMPLO;
        for (int i = 0; i < 3; i++) {
            publicar(evento, "6f1d3a52-6e8b-3c1e-9f3a-1b2c3d4e5f60");
        }
        publicar("{\"versaoContrato\":99}", "invalida");

        aguardar(() -> naFila(TopologiaDoRegistro.DLQ) == 1 && naFila(TopologiaDoRegistro.FILA) == 0);
        Thread.sleep(500);

        assertEquals(1, naFila(TopologiaDoRegistro.DLQ));
        assertEquals(0, naFila(TopologiaDoRegistro.FILA));
        mvc.perform(get("/api/registros")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/registros/13"))
                .andExpect(jsonPath("$.registro.criador").value("ana"))
                .andExpect(jsonPath("$.registro.quantidadeTrechos").value(2))
                .andExpect(jsonPath("$.conteudo.trechos[1].vaga.numero").value(7))
                .andExpect(jsonPath("$.conteudo.aeronave.capacidadePassageiros").value(186));
        mvc.perform(get("/api/registros/999")).andExpect(status().isNotFound());
    }
}
