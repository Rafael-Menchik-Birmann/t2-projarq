package br.com.planosdevoo.gestao.infra.adapters.out.mensageria;

import br.com.planosdevoo.gestao.domain.model.eventos.AprovacaoEfetivada;
import br.com.planosdevoo.gestao.domain.model.eventos.SituacaoDePublicacao;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.PublicadorDeAprovacoes;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Adaptador da porta {@link PublicadorDeAprovacoes} por OUTBOX TRANSACIONAL.
 * <p>
 * {@link #registrar} NÃO fala com o RabbitMQ: apenas grava a mensagem (já serializada no contrato v1) na
 * tabela {@code outbox_aprovacao}, dentro da transação da aprovação. Se a aprovação for desfeita, a linha
 * também é; se for confirmada, a intenção de envio sobrevive a quedas da aplicação e do broker.
 * O envio efetivo é feito por {@link RetransmissorDoOutbox}.
 */
@Component
public class PublicadorDeAprovacoesOutbox implements PublicadorDeAprovacoes {

    private static final Logger LOG = LoggerFactory.getLogger(PublicadorDeAprovacoesOutbox.class);

    private final OutboxAprovacaoSpringDataRepository outbox;
    private final ObjectMapper json;

    public PublicadorDeAprovacoesOutbox(OutboxAprovacaoSpringDataRepository outbox, ObjectMapper json) {
        this.outbox = outbox;
        this.json = json;
    }

    @Override
    public void registrar(AprovacaoEfetivada evento) {
        int inseridas = outbox.registrarSeAusente(evento.eventoId().toString(), evento.planoId(),
                TopologiaDeMensagens.VERSAO_CONTRATO, TopologiaDeMensagens.TIPO, serializar(evento));
        if (inseridas > 0) {
            LOG.info("Outbox: intenção de envio registrada para o plano {} (evento {})", evento.planoId(), evento.eventoId());
        }
    }

    @Override
    public void solicitarReenvio(AprovacaoEfetivada evento) {
        registrar(evento);
        outbox.solicitarReenvio(evento.eventoId().toString());
        LOG.info("Outbox: reenvio solicitado para o plano {} (evento {})", evento.planoId(), evento.eventoId());
    }

    @Override
    public List<SituacaoDePublicacao> situacoes() {
        return outbox.findAllByOrderByIdAsc().stream().map(OutboxAprovacaoJpaEntity::paraDominio).toList();
    }

    private String serializar(AprovacaoEfetivada evento) {
        try {
            return json.writeValueAsString(MensagemPlanoAprovadoV1.de(evento));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Falha ao serializar a mensagem do plano " + evento.planoId(), e);
        }
    }
}
