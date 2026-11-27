package br.com.planosdevoo.dominio;

import br.com.planosdevoo.dominio.ocupacao.Reserva;
import br.com.planosdevoo.dominio.ocupacao.ReservaVaga;
import br.com.planosdevoo.dominio.planos.PlanoDeVoo;
import br.com.planosdevoo.dominio.rede.Altitude;
import br.com.planosdevoo.dominio.tempo.IntervaloDeTempo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static br.com.planosdevoo.dominio.Cenario.as;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ControleDeOcupacaoTest {

    private final Cenario c = new Cenario();

    @Test
    void reservaUmaLinhaPorRecursoEPorSlot() {
        // PR-AZU POA→CWB (plano 2 dos dados iniciais): R1/32000 10:40–11:07, R4/32000 11:07–11:25, CWB#5 11:25–12:10
        PlanoDeVoo p = c.plano(c.azu, c.poa, c.cwb, as(10, 40));
        p.incluirTrecho(c.sobrevoo("R1", 32_000, as(10, 40)));
        p.incluirTrecho(c.pouso("R4", 32_000, as(11, 7), 5, 45));

        List<Reserva> reservas = c.controle.reservar(p);

        assertEquals(5, reservas.size());   // R1: 10h e 11h; R4: 11h; CWB#5: 11h e 12h
        assertEquals(2, reservas.stream().filter(r -> r instanceof ReservaVaga).count());
    }

    @Test
    void mesmoRecursoUsadoDuasVezesPeloProprioPlanoGeraUmaUnicaReserva() {
        // POA→FLN→POA→FLN em menos de 1 hora, sempre a 30.000 pés: R1 é usada duas vezes no slot das 20h
        PlanoDeVoo p = c.plano(c.goa, c.poa, c.fln, as(20, 0));
        p.incluirTrecho(c.sobrevoo("R1", 30_000, as(20, 0)));
        p.incluirTrecho(c.sobrevoo("R8", 30_000, as(20, 26)));
        p.incluirTrecho(c.pouso("R1", 30_000, as(20, 52), 1, 30));   // 20:52–21:18 → slots 20h e 21h

        List<Reserva> reservas = c.controle.reservar(p);
        long r1 = reservas.stream().filter(r -> r instanceof br.com.planosdevoo.dominio.ocupacao.ReservaAerovia a
                && a.getAerovia().getId().equals("R1")).count();
        assertEquals(2, r1);
    }

    @Test
    void consultaDeDisponibilidadeConsideraTodosOsSlotsDoPeriodo() {
        PlanoDeVoo p = c.plano(c.goa, c.poa, c.gru, as(8, 10));
        p.incluirTrecho(c.pouso("R2", 30_000, as(8, 10), 10, 60));
        c.aprovado(p);

        List<Altitude> livres7a8 = c.controle.altitudesDisponiveis(c.r("R2"), new IntervaloDeTempo(as(7, 0), as(8, 0)));
        List<Altitude> livres7a9 = c.controle.altitudesDisponiveis(c.r("R2"), new IntervaloDeTempo(as(7, 0), as(8, 30)));
        assertTrue(livres7a8.contains(Altitude.de(30_000)));
        assertFalse(livres7a9.contains(Altitude.de(30_000)));
        assertEquals(10, livres7a9.size());

        assertEquals(114, c.controle.vagasDisponiveis(c.gru, new IntervaloDeTempo(as(10, 0), as(10, 5))).size());
        assertEquals(115, c.controle.vagasDisponiveis(c.gru, new IntervaloDeTempo(as(11, 0), as(12, 0))).size());
    }

    @Test
    void cancelamentoLiberaAsReservas() {
        PlanoDeVoo p = c.plano(c.goa, c.poa, c.gru, as(8, 10));
        p.incluirTrecho(c.pouso("R2", 30_000, as(8, 10), 10, 60));
        c.aprovado(p);
        assertEquals(4, c.reservas.todas.size());

        p.cancelar(Cenario.AGORA);
        assertEquals(4, c.controle.liberar(p));
        assertTrue(c.reservas.todas.isEmpty());
    }
}
