package br.com.planosdevoo.gestao.domain.model;

import br.com.planosdevoo.gestao.Cenario;
import br.com.planosdevoo.gestao.domain.model.comum.AcessoNegadoException;
import br.com.planosdevoo.gestao.domain.model.comum.OperacaoNaoPermitidaException;
import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.planos.Pouso;
import br.com.planosdevoo.gestao.domain.model.planos.SituacaoPlano;
import br.com.planosdevoo.gestao.domain.model.planos.Trecho;
import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.rede.VagaRef;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static br.com.planosdevoo.gestao.Cenario.AGORA;
import static br.com.planosdevoo.gestao.Cenario.as;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanoDeVooTest {

    private final Cenario c = new Cenario();

    private PlanoDeVoo poaCwb() {
        PlanoDeVoo p = c.plano(c.goa, "POA", "CWB", as(10, 0));
        p.incluirTrecho(c.sobrevoo("R1", 30_000, as(10, 0)));
        p.incluirTrecho(c.pouso("R4", 30_000, as(10, 26), 1, 30));
        return p;
    }

    @Test
    void nasceEmEdicaoDoCriadorEOSistemaCalculaAsChegadas() {
        PlanoDeVoo p = poaCwb();
        assertEquals(SituacaoPlano.EM_EDICAO, p.getSituacao());
        assertEquals("ana", p.getCriador());
        assertEquals(as(10, 26), p.trecho(1).getChegada());
        assertEquals(as(10, 44), p.trecho(2).getChegada());
        assertEquals(as(11, 14), p.trecho(2).entradaEsperadaNaProxima());
    }

    @Test
    void somenteOCriadorOperaSobreOPlano() {
        PlanoDeVoo p = poaCwb();
        assertDoesNotThrow(() -> p.exigirCriador("ana"));
        assertThrows(AcessoNegadoException.class, () -> p.exigirCriador("bruno"));
    }

    @Test
    void removerTrechoRenumeraOsSeguintes() {
        PlanoDeVoo p = poaCwb();
        p.removerTrecho(1);
        assertEquals(1, p.getPercurso().size());
        assertEquals("R4", p.trecho(1).getAerovia().id());
    }

    @Test
    void trocarAeronaveRecalculaChegadasMasNaoAsEntradas() {
        PlanoDeVoo p = poaCwb();
        p.alterarDados(c.piloto, c.azu, "POA", "CWB", as(10, 0));
        assertEquals(as(10, 27), p.trecho(1).getChegada());
        assertEquals(as(10, 26), p.trecho(2).getEntradaPrevista());
    }

    @Test
    void vagaDoPousoDeveSerDoAeroportoDeDestinoDaAerovia() {
        assertThrows(RegraDeNegocioException.class, () -> new Trecho(c.r("R1"), Altitude.de(30_000), as(10, 0),
                new Pouso(new VagaRef("CWB", 1), 30)));
    }

    @Test
    void somentePlanoEmEdicaoPodeSerModificado() {
        PlanoDeVoo aprovado = poaCwb();
        aprovado.aprovar(Instant.now());
        assertTrue(aprovado.getAprovadoEm() != null);
        assertThrows(OperacaoNaoPermitidaException.class, () -> aprovado.removerTrecho(1));
        assertThrows(OperacaoNaoPermitidaException.class, aprovado::abandonar);

        PlanoDeVoo abandonado = poaCwb();
        abandonado.abandonar();
        assertThrows(OperacaoNaoPermitidaException.class, () -> abandonado.aprovar(Instant.now()));
    }

    @Test
    void cancelamentoSomenteDeAprovadoAntesDaPartida() {
        PlanoDeVoo p = poaCwb();
        assertThrows(OperacaoNaoPermitidaException.class, () -> p.cancelar(AGORA));
        p.aprovar(Instant.now());
        assertThrows(OperacaoNaoPermitidaException.class, () -> p.cancelar(as(10, 0)));
        p.cancelar(AGORA);
        assertEquals(SituacaoPlano.CANCELADO, p.getSituacao());
    }
}
