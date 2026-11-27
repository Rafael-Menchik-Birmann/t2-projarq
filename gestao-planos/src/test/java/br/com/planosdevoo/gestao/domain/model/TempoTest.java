package br.com.planosdevoo.gestao.domain.model;

import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;
import br.com.planosdevoo.gestao.domain.model.tempo.IntervaloDeTempo;
import br.com.planosdevoo.gestao.domain.model.tempo.SlotHorario;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static br.com.planosdevoo.gestao.Cenario.as;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TempoTest {

    private static List<Integer> horas(IntervaloDeTempo intervalo) {
        return intervalo.slots().stream().map(s -> s.inicio().getHour()).toList();
    }

    @Test
    void exemploDoEnunciadoParaAerovia_1552a1707_ocupaTresSlots() {
        assertEquals(List.of(15, 16, 17), horas(new IntervaloDeTempo(as(15, 52), as(17, 7))));
    }

    @Test
    void exemploDoEnunciadoParaVaga_chegada1550ePermanencia20_ocupaDoisSlots() {
        assertEquals(List.of(15, 16), horas(IntervaloDeTempo.aPartirDe(as(15, 50), Duration.ofMinutes(20))));
    }

    @Test
    void fimExclusivo_saidaExatamenteNaHoraCheiaNaoOcupaOSlotSeguinte() {
        assertEquals(List.of(16), horas(new IntervaloDeTempo(as(16, 0), as(17, 0))));
    }

    @Test
    void intervaloQueAtravessaAMeiaNoiteOcupaSlotsDoDiaSeguinte() {
        List<SlotHorario> slots = new IntervaloDeTempo(as(23, 30), as(23, 30).plusMinutes(90)).slots();
        assertEquals(2, slots.size());
        assertEquals(LocalDateTime.of(2027, 1, 16, 0, 0), slots.get(1).inicio());
    }

    @Test
    void slotDeveComecarEmHoraCheia() {
        assertThrows(RegraDeNegocioException.class, () -> new SlotHorario(as(10, 30)));
    }

    @Test
    void intervaloVazioOuInvertidoEhRejeitado() {
        assertThrows(RegraDeNegocioException.class, () -> new IntervaloDeTempo(as(10, 0), as(10, 0)));
        assertThrows(RegraDeNegocioException.class, () -> new IntervaloDeTempo(as(10, 0), as(9, 0)));
    }
}
