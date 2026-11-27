package br.com.planosdevoo.dominio.planos;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.Duration;

/** Sobrevoo: não utiliza vaga, não reabastece; a distância continua acumulada. */
@Entity
@DiscriminatorValue(Sobrevoo.TIPO)
public class Sobrevoo extends PassagemAeroporto {

    public static final String TIPO = "SOBREVOO";

    public Sobrevoo() {
    }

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
