package br.com.planosdevoo.gestao.domain.model.planos;

import java.time.Duration;

/** O que ocorre ao chegar ao aeroporto de destino de um trecho: sobrevoo ou pouso. */
public sealed interface PassagemAeroporto permits Sobrevoo, Pouso {

    /** Verdadeiro se a aeronave é reabastecida antes de prosseguir (reinicia o controle de autonomia). */
    boolean reabastece();

    /** Tempo em solo antes de entrar na próxima aerovia. */
    Duration tempoEmSolo();

    /** SOBREVOO ou POUSO. */
    String tipo();
}
