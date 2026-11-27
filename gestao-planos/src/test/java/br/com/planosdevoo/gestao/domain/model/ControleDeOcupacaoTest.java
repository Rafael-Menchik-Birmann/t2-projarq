package br.com.planosdevoo.gestao.domain.model;

import br.com.planosdevoo.gestao.Cenario;
import br.com.planosdevoo.gestao.domain.model.ocupacao.Reserva;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ReservaAerovia;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ReservaVaga;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.tempo.IntervaloDeTempo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static br.com.planosdevoo.gestao.Cenario.as;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ControleDeOcupacaoTest {

    private final Cenario c = new Cenario();

    @Test
    void reservaUmaLinhaPorRecursoEPorSlot() {
        PlanoDeVoo p = c.plano(c.azu, "POA", "CWB", as(10, 40));
        p.incluirTrecho(c.sobrevoo("R1", 32_000, as(10, 40)));
        p.incluirTrecho(c.pouso("R4", 32_000, as(11, 7), 5, 45));
        List<Reserva> reservas = c.controle.reservar(p);
        assertEquals(5, reservas.size());
        assertEquals(2, reservas.stream().filter(r -> r instanceof ReservaVaga).count());
    }

    @Test
    void mesmoRecursoUsadoDuasVezesPeloProprioPlanoGeraUmaUnicaReserva() {
        PlanoDeVoo p = c.plano(c.goa, "POA", "FLN", as(20, 0));
        p.incluirTrecho(c.sobrevoo("R1", 30_000, as(20, 0)));
        p.incluirTrecho(c.sobrevoo("R8", 30_000, as(20, 26)));
        p.incluirTrecho(c.pouso("R1", 30_000, as(20, 52), 1, 30));
        long r1 = c.controle.reservar(p).stream()
                .filter(r -> r instanceof ReservaAerovia a && a.aeroviaId().equals("R1")).count();
        assertEquals(2, r1);
    }

    @Test
    void disponibilidadeConsideraTodosOsSlotsDoPeriodo() {
        PlanoDeVoo p = c.plano(c.goa, "POA", "GRU", as(8, 10));
        p.incluirTrecho(c.pouso("R2", 30_000, as(8, 10), 10, 60));
        c.aprovado(p);
        assertTrue(c.controle.altitudesDisponiveis("R2", new IntervaloDeTempo(as(7, 0), as(8, 0))).contains(Altitude.de(30_000)));
        assertFalse(c.controle.altitudesDisponiveis("R2", new IntervaloDeTempo(as(7, 0), as(8, 30))).contains(Altitude.de(30_000)));
        assertEquals(114, c.controle.vagasDisponiveis(c.cadastro.aeroporto("GRU").orElseThrow(),
                new IntervaloDeTempo(as(10, 0), as(10, 5))).size());
    }
}
