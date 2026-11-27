package br.com.planosdevoo.gestao.infra.adapters.in.inicializacao;

import br.com.planosdevoo.gestao.domain.ports.in.usecases.registro.PublicarAprovacoesExistentesUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Adaptador de entrada acionado na inicialização: garante que todos os planos já aprovados (inclusive os da
 * carga inicial) tenham a comunicação registrada no outbox — e, portanto, cheguem ao registro pelo RabbitMQ.
 * Idempotente (id do evento estável por plano): reinicializações não criam duplicatas.
 */
@Component
@ConditionalOnProperty(name = "app.outbox.publicar-aprovacoes-existentes", havingValue = "true", matchIfMissing = true)
public class ComunicacaoDasAprovacoesNaInicializacao implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(ComunicacaoDasAprovacoesNaInicializacao.class);

    private final PublicarAprovacoesExistentesUseCase publicar;

    public ComunicacaoDasAprovacoesNaInicializacao(PublicarAprovacoesExistentesUseCase publicar) {
        this.publicar = publicar;
    }

    @Override
    public void run(ApplicationArguments args) {
        int planos = publicar.publicarAprovacoesExistentes();
        LOG.info("Inicialização: {} plano(s) aprovado(s) conferido(s) no outbox (novos são enviados ao registro)", planos);
    }
}
