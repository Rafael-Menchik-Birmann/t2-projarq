package br.com.planosdevoo.gestao.infra;

import br.com.planosdevoo.gestao.domain.model.eventos.AprovacaoEfetivada;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.registro.PublicarAprovacoesExistentesUseCase;
import br.com.planosdevoo.gestao.infra.adapters.out.mensageria.TopologiaDeMensagens;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Produtor real: PostgreSQL + RabbitMQ em contêineres. Uma fila de teste ligada à exchange faz o papel do
 * consumidor. Verifica: carga inicial chega pelo fluxo de mensagens; só aprovação efetivada publica; outbox
 * passa a PUBLICADA após o confirm do broker; reenvio repete o MESMO eventoId; nova inicialização não duplica.
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(properties = {"app.relogio.agora=2026-12-01T12:00:00", "eureka.client.enabled=false",
        "app.outbox.intervalo-ms=200", "app.outbox.atraso-inicial-ms=0"})
@AutoConfigureMockMvc
@Import({CadastroDaRedeDeTeste.class, RetransmissorIntegracaoTest.FilaDeTeste.class})
class RetransmissorIntegracaoTest {

    static final String FILA = "teste.aprovacoes";

    @TestConfiguration
    static class FilaDeTeste {
        @Bean
        Queue filaDeTeste() {
            return new Queue(FILA, true);
        }

        @Bean
        Binding ligacaoDeTeste(Queue filaDeTeste, TopicExchange exchangeDeAprovacoes) {
            return BindingBuilder.bind(filaDeTeste).to(exchangeDeAprovacoes).with(TopologiaDeMensagens.ROUTING_KEY);
        }
    }

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Container
    @ServiceConnection
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:3.13-management-alpine");

    @Autowired
    RabbitTemplate template;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper json;
    @Autowired
    PublicarAprovacoesExistentesUseCase publicarExistentes;

    private final List<Message> recebidas = new ArrayList<>();

    private void drenar() {
        Message m;
        while ((m = template.receive(FILA, 300)) != null) {
            recebidas.add(m);
        }
    }

    private int pendentes() {
        return jdbc.queryForObject("SELECT count(*) FROM outbox_aprovacao WHERE estado = 'PENDENTE'", Integer.class);
    }

    private void aguardar(BooleanSupplier condicao) throws InterruptedException {
        for (int i = 0; i < 100 && !condicao.getAsBoolean(); i++) {
            Thread.sleep(200);
        }
    }

    @Test
    void cargaInicialAprovacaoReenvioEReinicializacao() throws Exception {
        // 1. carga inicial: os 9 planos aprovados seguem pelo RabbitMQ
        aguardar(() -> pendentes() == 0);
        drenar();
        assertEquals(9, recebidas.size());
        Message primeira = recebidas.get(0);
        assertEquals(MessageDeliveryMode.PERSISTENT, primeira.getMessageProperties().getReceivedDeliveryMode());
        assertEquals("application/json", primeira.getMessageProperties().getContentType());
        JsonNode corpo = json.readTree(new String(primeira.getBody(), StandardCharsets.UTF_8));
        assertEquals(1, corpo.get("versaoContrato").asInt());
        assertEquals(AprovacaoEfetivada.idDoEvento(corpo.get("planoId").asLong()).toString(), corpo.get("eventoId").asText());
        assertEquals(corpo.get("eventoId").asText(), primeira.getMessageProperties().getMessageId());
        assertTrue(corpo.get("trechos").size() > 0);

        // 2. validação não publica; aprovação efetivada publica
        mvc.perform(post("/api/planos/11/aprovacao").with(httpBasic("ana", "ana123"))).andExpect(status().isOk());
        aguardar(() -> pendentes() == 0);
        drenar();
        assertEquals(10, recebidas.size());
        assertEquals("11", new String(recebidas.get(9).getBody(), StandardCharsets.UTF_8).replaceAll(".*\"planoId\":(\\d+).*", "$1"));

        // 3. reenvio: mesma mensagem (mesmo eventoId) de novo — o consumidor é que garante não duplicar
        mvc.perform(post("/api/operacao/publicacoes/1/reenvio").with(httpBasic("ana", "ana123"))).andExpect(status().isOk());
        aguardar(() -> pendentes() == 0);
        drenar();
        assertEquals(11, recebidas.size());
        assertEquals(AprovacaoEfetivada.idDoEvento(1L).toString(), recebidas.get(10).getMessageProperties().getMessageId());

        // 4. "reinicialização": a recuperação dos planos aprovados roda de novo sem criar novas mensagens
        publicarExistentes.publicarAprovacoesExistentes();
        Thread.sleep(1000);
        drenar();
        assertEquals(11, recebidas.size());
        assertEquals(10, (int) jdbc.queryForObject("SELECT count(*) FROM outbox_aprovacao", Integer.class));
    }
}
