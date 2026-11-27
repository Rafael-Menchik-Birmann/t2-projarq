package br.com.planosdevoo.dominio.tempo;

import br.com.planosdevoo.dominio.comum.RegraDeNegocioException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Value object: slot de uma hora, sempre alinhado à hora cheia ([inicio, inicio + 1h)).
 * É a unidade de controle de ocupação de altitudes e vagas.
 */
public record SlotHorario(LocalDateTime inicio) implements Comparable<SlotHorario> {

    public SlotHorario {
        Objects.requireNonNull(inicio, "início do slot é obrigatório");
        if (!inicio.equals(inicio.truncatedTo(ChronoUnit.HOURS))) {
            throw new RegraDeNegocioException("Slot deve começar em hora cheia: " + inicio);
        }
    }

    /** Slot que contém o instante informado. */
    public static SlotHorario contendo(LocalDateTime instante) {
        return new SlotHorario(instante.truncatedTo(ChronoUnit.HOURS));
    }

    public LocalDateTime fim() {
        return inicio.plusHours(1);
    }

    public SlotHorario proximo() {
        return new SlotHorario(fim());
    }

    @Override
    public int compareTo(SlotHorario outro) {
        return inicio.compareTo(outro.inicio);
    }

    @Override
    public String toString() {
        return inicio.toLocalDate() + " " + inicio.toLocalTime() + "–" + fim().toLocalTime();
    }
}
