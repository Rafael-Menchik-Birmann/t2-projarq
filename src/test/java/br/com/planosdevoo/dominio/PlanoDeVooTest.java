package br.com.planosdevoo.dominio;

import br.com.planosdevoo.dominio.comum.OperacaoNaoPermitidaException;
import br.com.planosdevoo.dominio.comum.RegraDeNegocioException;
import br.com.planosdevoo.dominio.planos.PlanoDeVoo;
import br.com.planosdevoo.dominio.planos.SituacaoPlano;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static br.com.planosdevoo.dominio.Cenario.as;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanoDeVooTest {

    private final Cenario c = new Cenario();

    private PlanoDeVoo poaCwb() {
        PlanoDeVoo p = c.plano(c.goa, c.poa, c.cwb, as(10, 0));
        p.incluirTrecho(c.sobrevoo("R1", 30_000, as(10, 0)));
        p.incluirTrecho(c.pouso("R4", 30_000, as(10, 26), 1, 30));
        return p;
    }

    @Test
    void nasceEmEdicaoEOSistemaCalculaAChegadaDeCadaTrecho() {
        PlanoDeVoo p = poaCwb();
        assertEquals(SituacaoPlano.EM_EDICAO, p.getSituacao());
        assertEquals(as(10, 26), p.trecho(1).getChegada());          // 363 km / 840 km/h = 26 min
        assertEquals(as(10, 44), p.trecho(2).getChegada());          // 245 km / 840 km/h = 18 min
        assertEquals(as(11, 14), p.trecho(2).entradaEsperadaNaProxima()); // + 30 min de permanência
        assertEquals(as(10, 44), p.chegadaAoDestino().orElseThrow());
    }

    @Test
    void removerTrechoRenumeraOsSeguintes() {
        PlanoDeVoo p = poaCwb();
        p.removerTrecho(1);
        assertEquals(1, p.getPercurso().size());
        assertEquals(1, p.trecho(1).getOrdem());
        assertEquals("R4", p.trecho(1).getAerovia().getId());
    }

    @Test
    void trocarAeronaveRecalculaChegadasMasNaoAsEntradasInformadas() {
        PlanoDeVoo p = poaCwb();
        p.alterarDados(c.piloto, c.azu, c.poa, c.cwb, as(10, 0));
        assertEquals(as(10, 27), p.trecho(1).getChegada());   // 363 / 830 = 26,24 → 27 min
        assertEquals(as(10, 26), p.trecho(2).getEntradaPrevista());
    }

    @Test
    void alterarTrechoSubstituiOsDados() {
        PlanoDeVoo p = poaCwb();
        p.alterarTrecho(2, c.pouso("R4", 31_000, as(10, 26), 2, 45));
        assertEquals(31_000, p.trecho(2).getAltitude().pes());
        assertEquals(2, p.getPercurso().size());
    }

    @Test
    void vagaDoPousoDeveSerDoAeroportoDeDestinoDaAerovia() {
        assertThrows(RegraDeNegocioException.class, () -> new br.com.planosdevoo.dominio.planos.Trecho(
                c.r("R1"), br.com.planosdevoo.dominio.rede.Altitude.de(30_000), as(10, 0),
                new br.com.planosdevoo.dominio.planos.Pouso(c.cwb.vaga(1).orElseThrow(), 30)));
    }

    @Test
    void horariosComSegundosSaoRejeitados() {
        assertThrows(RegraDeNegocioException.class, () -> c.plano(c.goa, c.poa, c.fln, as(10, 0).plusSeconds(30)));
    }

    @Test
    void somentePlanoEmEdicaoPodeSerModificado() {
        PlanoDeVoo aprovado = poaCwb();
        aprovado.aprovar();
        assertThrows(OperacaoNaoPermitidaException.class, () -> aprovado.removerTrecho(1));
        assertThrows(OperacaoNaoPermitidaException.class, () -> aprovado.incluirTrecho(c.sobrevoo("R1", 30_000, as(12, 0))));
        assertThrows(OperacaoNaoPermitidaException.class, () -> aprovado.abandonar());

        PlanoDeVoo abandonado = poaCwb();
        abandonado.abandonar();
        assertEquals(SituacaoPlano.ABANDONADO, abandonado.getSituacao());
        assertThrows(OperacaoNaoPermitidaException.class, abandonado::aprovar);
        assertThrows(OperacaoNaoPermitidaException.class, () -> abandonado.alterarDados(c.piloto, c.goa, c.poa, c.cwb, as(11, 0)));
    }

    @Test
    void cancelamentoSomenteDePlanoAprovadoAntesDaPartida() {
        PlanoDeVoo p = poaCwb();
        assertThrows(OperacaoNaoPermitidaException.class, () -> p.cancelar(Cenario.AGORA));   // em edição

        p.aprovar();
        LocalDateTime depoisDaPartida = as(10, 0);
        assertTrue(p.foiExecutado(depoisDaPartida));
        assertThrows(OperacaoNaoPermitidaException.class, () -> p.cancelar(depoisDaPartida));

        assertFalse(p.foiExecutado(Cenario.AGORA));
        p.cancelar(Cenario.AGORA);
        assertEquals(SituacaoPlano.CANCELADO, p.getSituacao());
        assertThrows(OperacaoNaoPermitidaException.class, () -> p.cancelar(Cenario.AGORA));
    }

    @Test
    void origemEDestinoDoPlanoDevemSerDiferentes() {
        assertThrows(RegraDeNegocioException.class, () -> c.plano(c.goa, c.poa, c.poa, as(10, 0)));
    }
}
