package br.com.planosdevoo.gestao.domain.model.planos;

import java.time.Duration;

/** Sobrevoo: não utiliza vaga e não reabastece; a distância continua acumulada. */
public record Sobrevoo() implements PassagemAeroporto {

    public static final String TIPO = "SOBREVOO";

    @Override
    public boolean reabastece() {
        return false;
    }

    @Override
    public Duration tempoEmSolo() {
        return Duration.ZERO;
    }

    @Override
    public String tipo() {
        return TIPO;
    }
}
