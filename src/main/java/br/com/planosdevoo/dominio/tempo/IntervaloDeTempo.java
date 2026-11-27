package br.com.planosdevoo.dominio.tempo;

import br.com.planosdevoo.dominio.comum.RegraDeNegocioException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Value object: intervalo semiaberto [inicio, fim).
 * <p>
 * Uma utilização parcial de um slot ocupa o slot inteiro; como o fim é exclusivo,
 * uma saída exatamente às 17:00 não ocupa o slot 17:00–18:00.
 */
public record IntervaloDeTempo(LocalDateTime inicio, LocalDateTime fim) {

    public IntervaloDeTempo {
        Objects.requireNonNull(inicio, "início do intervalo é obrigatório");
        Objects.requireNonNull(fim, "fim do intervalo é obrigatório");
        if (!fim.isAfter(inicio)) {
            throw new RegraDeNegocioException("O fim do intervalo deve ser posterior ao início (" + inicio + " – " + fim + ")");
        }
    }

    public static IntervaloDeTempo aPartirDe(LocalDateTime inicio, Duration duracao) {
        return new IntervaloDeTempo(inicio, inicio.plus(duracao));
    }

    public Duration duracao() {
        return Duration.between(inicio, fim);
    }

    /** Slots de uma hora (alinhados à hora cheia) tocados por este intervalo. */
    public List<SlotHorario> slots() {
        List<SlotHorario> slots = new ArrayList<>();
        SlotHorario slot = SlotHorario.contendo(inicio);
        while (slot.inicio().isBefore(fim)) {
            slots.add(slot);
            slot = slot.proximo();
        }
        return slots;
    }

    /** Verdadeiro se este intervalo está inteiramente dentro de [inicioOutro, fimOutro]. */
    public boolean estaContidoEm(LocalDateTime inicioOutro, LocalDateTime fimOutro) {
        return !inicio.isBefore(inicioOutro) && !fim.isAfter(fimOutro);
    }

    @Override
    public String toString() {
        return "[" + inicio + ", " + fim + ")";
    }
}
