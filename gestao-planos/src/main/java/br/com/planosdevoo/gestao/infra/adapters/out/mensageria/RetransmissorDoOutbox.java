package br.com.planosdevoo.gestao.infra.adapters.out.mensageria;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Retransmissor do outbox: periodicamente lê as linhas PENDENTES e as publica no RabbitMQ.
 * <p>
 * Distingue TENTATIVA de PUBLICAÇÃO CONFIRMADA: a linha só passa a PUBLICADA quando o broker devolve
 * publisher confirm positivo (ack) e a mensagem não foi devolvida por falta de fila (mandatory/return).
 * Qualquer outra situação — broker fora do ar, timeout do confirm, nack, mensagem sem rota — mantém a linha
 * PENDENTE, incrementa {@code tentativas}, grava {@code ultimo_erro} e agenda nova tentativa (espera crescente).
 * <p>
 * Os instantes operacionais (tentativas, publicação) usam o relógio real, não o relógio de negócio da gestão.
 * <p>
 * Entrega "pelo menos uma vez": se a aplicação cair depois do envio e antes de marcar PUBLICADA, a mensagem
 * é enviada de novo na retomada — o consumidor é idempotente pelo {@code eventoId}.
 */
@Component
@ConditionalOnProperty(name = "app.outbox.retransmissor.habilitado", havingValue = "true", matchIfMissing = true)
public class RetransmissorDoOutbox {

    private static final Logger LOG = LoggerFactory.getLogger(RetransmissorDoOutbox.class);

    private final OutboxAprovacaoSpringDataRepository outbox;
    private final RabbitTemplate rabbit;
    private final TransactionTemplate transacao;
    private final int lote;
    private final long esperaConfirmacaoMs;

    public RetransmissorDoOutbox(OutboxAprovacaoSpringDataRepository outbox, RabbitTemplate rabbit,
                                 TransactionTemplate transacao,
                                 @Value("${app.outbox.lote:50}") int lote,
                                 @Value("${app.outbox.espera-confirmacao-ms:5000}") long esperaConfirmacaoMs) {
        this.outbox = outbox;
        this.rabbit = rabbit;
        this.transacao = transacao;
        this.lote = lote;
        this.esperaConfirmacaoMs = esperaConfirmacaoMs;
    }

    @Scheduled(fixedDelayString = "${app.outbox.intervalo-ms:2000}", initialDelayString = "${app.outbox.atraso-inicial-ms:5000}")
    public void retransmitirPendentes() {
        transacao.executeWithoutResult(status -> {
            List<OutboxAprovacaoJpaEntity> pendentes = outbox.pendentesParaEnvio(lote);
            for (OutboxAprovacaoJpaEntity linha : pendentes) {
                publicar(linha);
            }
        });
    }

    private void publicar(OutboxAprovacaoJpaEntity linha) {
        linha.registrarTentativa();
        try {
            CorrelationData confirmacao = new CorrelationData(linha.getEventoId().toString());
            rabbit.send(TopologiaDeMensagens.EXCHANGE, TopologiaDeMensagens.ROUTING_KEY, mensagem(linha), confirmacao);
            CorrelationData.Confirm resposta = confirmacao.getFuture().get(esperaConfirmacaoMs, TimeUnit.MILLISECONDS);
            if (confirmacao.getReturned() != null) {
                throw new IllegalStateException("mensagem devolvida pelo broker (nenhuma fila ligada à rota "
                        + TopologiaDeMensagens.ROUTING_KEY + "): " + confirmacao.getReturned().getReplyText());
            }
            if (!resposta.isAck()) {
                throw new IllegalStateException("broker recusou a publicação (nack): " + resposta.getReason());
            }
            linha.marcarPublicada(Instant.now());
            LOG.info("Publicação CONFIRMADA pelo broker: plano {} (evento {}, tentativa {})",
                    linha.getPlanoId(), linha.getEventoId(), linha.getTentativas());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            falhou(linha, "interrompido aguardando confirmação");
        } catch (TimeoutException e) {
            falhou(linha, "sem confirmação do broker em " + esperaConfirmacaoMs + " ms");
        } catch (ExecutionException e) {
            falhou(linha, String.valueOf(e.getCause()));
        } catch (RuntimeException e) {
            falhou(linha, e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private void falhou(OutboxAprovacaoJpaEntity linha, String erro) {
        linha.registrarFalha(erro, Instant.now());
        LOG.warn("Publicação NÃO confirmada (continua PENDENTE): plano {} (evento {}, tentativa {}): {}",
                linha.getPlanoId(), linha.getEventoId(), linha.getTentativas(), erro);
    }

    private static Message mensagem(OutboxAprovacaoJpaEntity linha) {
        return MessageBuilder.withBody(linha.getPayload().getBytes(StandardCharsets.UTF_8))
                .setContentType("application/json")
                .setContentEncoding("UTF-8")
                .setMessageId(linha.getEventoId().toString())
                .setType(linha.getTipo())
                .setTimestamp(new Date())
                .setHeader(TopologiaDeMensagens.HEADER_VERSAO, linha.getVersaoContrato())
                .setHeader(TopologiaDeMensagens.HEADER_PLANO, linha.getPlanoId())
                .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                .build();
    }
}
