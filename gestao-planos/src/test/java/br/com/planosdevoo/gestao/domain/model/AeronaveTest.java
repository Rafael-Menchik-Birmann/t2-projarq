package br.com.planosdevoo.gestao.domain.model;

import br.com.planosdevoo.gestao.Cenario;
import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;
import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.tempo.IntervaloDeTempo;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static br.com.planosdevoo.gestao.Cenario.as;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AeronaveTest {

    private final Cenario c = new Cenario();

    @Test
    void tempoDeVooEhDistanciaSobreVelocidadeArredondadoParaCimaAoMinuto() {
        assertEquals(Duration.ofMinutes(26), c.goa.tempoDeVoo(363));
        assertEquals(Duration.ofMinutes(62), c.goa.tempoDeVoo(865));
        assertEquals(Duration.ofMinutes(36), c.lev.tempoDeVoo(360));
    }

    @Test
    void limiteSemReabastecerEh85PorCentoDaAutonomia() {
        assertEquals(765.0, c.lev.limiteSemReabastecerKm(), 1e-9);
        assertEquals(4590.0, c.goa.limiteSemReabastecerKm(), 1e-9);
    }

    @Test
    void particularSomente25a27milPes() {
        IntervaloDeTempo uso = new IntervaloDeTempo(as(10, 0), as(10, 30));
        assertTrue(c.jet.verificarOperacao(Altitude.de(25_000), uso).isEmpty());
        assertTrue(c.jet.verificarOperacao(Altitude.de(27_000), uso).isEmpty());
        assertFalse(c.jet.verificarOperacao(Altitude.de(28_000), uso).isEmpty());
    }

    @Test
    void passageirosAPartirDe28milPes() {
        IntervaloDeTempo uso = new IntervaloDeTempo(as(10, 0), as(10, 30));
        assertFalse(c.goa.verificarOperacao(Altitude.de(27_000), uso).isEmpty());
        assertTrue(c.goa.verificarOperacao(Altitude.de(28_000), uso).isEmpty());
    }

    @Test
    void cargaQualquerAltitudeMasTodoOUsoEntre00e06() {
        Altitude a = Altitude.de(25_000);
        assertTrue(c.ltm.verificarOperacao(a, new IntervaloDeTempo(as(5, 30), as(6, 0))).isEmpty());
        assertFalse(c.ltm.verificarOperacao(a, new IntervaloDeTempo(as(5, 30), as(6, 1))).isEmpty());
        assertFalse(c.ltm.verificarOperacao(a, new IntervaloDeTempo(as(6, 0), as(6, 30))).isEmpty());
    }

    @Test
    void altitudeForaDaFaixaOuForaDoIncrementoEhInvalida() {
        assertThrows(RegraDeNegocioException.class, () -> Altitude.de(24_000));
        assertThrows(RegraDeNegocioException.class, () -> Altitude.de(30_500));
        assertEquals(11, Altitude.todas().size());
    }
}
