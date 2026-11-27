package br.com.planosdevoo.gestao.infra.adapters.out.mensageria;

import br.com.planosdevoo.gestao.domain.model.eventos.AprovacaoEfetivada;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.PublicadorDeAprovacoes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * ETAPAS 1–3 — adaptador provisório da porta {@link PublicadorDeAprovacoes}: apenas registra no log o
 * ponto exato em que uma aprovação é efetivada. Na etapa 4 é substituído pelo outbox transacional +
 * publicação no RabbitMQ, sem alterar o caso de uso de aprovação.
 */
@Component
public class PublicadorDeAprovacoesLog implements PublicadorDeAprovacoes {

    private static final Logger LOG = LoggerFactory.getLogger(PublicadorDeAprovacoesLog.class);

    @Override
    public void registrar(AprovacaoEfetivada evento) {
        LOG.info("Aprovação efetivada: plano {} (evento {}), {} trecho(s), criador {}",
                evento.planoId(), evento.eventoId(), evento.trechos().size(), evento.criador());
    }
}
