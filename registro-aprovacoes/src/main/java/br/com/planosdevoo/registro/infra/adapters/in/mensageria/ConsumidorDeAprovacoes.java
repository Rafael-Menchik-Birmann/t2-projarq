package br.com.planosdevoo.registro.infra.adapters.in.mensageria;

import br.com.planosdevoo.registro.domain.model.ConteudoInvalidoException;
import br.com.planosdevoo.registro.domain.ports.in.usecases.RegistrarAprovacaoCommand;
import br.com.planosdevoo.registro.domain.ports.in.usecases.RegistrarAprovacaoUseCase;
import br.com.planosdevoo.registro.domain.ports.in.usecases.ResultadoRegistro;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Adaptador de ENTRADA por mensageria: consome a fila {@value TopologiaDoRegistro#FILA}.
 * <p>
 * Confirmação (ack) somente após a gravação: o contêiner está em modo AUTO, que envia o ack quando este
 * método termina normalmente — e ele só termina depois que a transação do registro foi confirmada.
 * Se a gravação falhar (ex.: banco fora do ar), a exceção propaga: a mensagem NÃO é confirmada, é
 * retentada com espera crescente e, esgotadas as tentativas, vai para a DLQ {@value TopologiaDoRegistro#DLQ}.
 * Mensagem fora do contrato é rejeitada sem reenfileirar e também termina na DLQ, sem gerar registro; como o
 * retry do contêiner trata todas as exceções igualmente, isso só acontece depois das mesmas tentativas.
 * Mensagem repetida (reenvio do outbox, reentrega do broker) é confirmada sem criar outro registro.
 */
@Component
public class ConsumidorDeAprovacoes {

    private static final Logger LOG = LoggerFactory.getLogger(ConsumidorDeAprovacoes.class);

    private final RegistrarAprovacaoUseCase registrar;
    private final TradutorDaMensagem tradutor;

    public ConsumidorDeAprovacoes(RegistrarAprovacaoUseCase registrar, TradutorDaMensagem tradutor) {
        this.registrar = registrar;
        this.tradutor = tradutor;
    }

    @RabbitListener(queues = TopologiaDoRegistro.FILA)
    public void receber(Message mensagem) {
        String corpo = new String(mensagem.getBody(), StandardCharsets.UTF_8);
        String id = mensagem.getMessageProperties().getMessageId();
        boolean reentrega = Boolean.TRUE.equals(mensagem.getMessageProperties().getRedelivered());
        RegistrarAprovacaoCommand comando;
        ResultadoRegistro resultado;
        try {
            comando = tradutor.paraComando(corpo);
            resultado = registrar.registrar(comando);
        } catch (ConteudoInvalidoException e) {
            LOG.error("Mensagem {} fora do contrato, enviada para a DLQ: {}", id, e.getMessage());
            throw new AmqpRejectAndDontRequeueException("mensagem fora do contrato: " + e.getMessage(), e);
        }
        if (resultado == ResultadoRegistro.REGISTRADO) {
            LOG.info("Aprovação REGISTRADA: plano {} (evento {}){}", comando.planoId(), comando.eventoId(),
                    reentrega ? " [reentrega]" : "");
        } else {
            LOG.info("Mensagem REPETIDA ignorada (idempotência): plano {} (evento {}){}", comando.planoId(),
                    comando.eventoId(), reentrega ? " [reentrega]" : "");
        }
    }
}
