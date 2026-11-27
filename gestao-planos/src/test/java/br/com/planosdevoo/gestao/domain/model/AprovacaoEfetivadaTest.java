package br.com.planosdevoo.gestao.domain.model;

import br.com.planosdevoo.gestao.Cenario;
import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;
import br.com.planosdevoo.gestao.domain.model.eventos.AprovacaoEfetivada;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import org.junit.jupiter.api.Test;

import static br.com.planosdevoo.gestao.Cenario.as;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AprovacaoEfetivadaTest {

    private final Cenario c = new Cenario();

    @Test
    void eventoTemIdentificadorDeterministicoECopiaDosDadosDoPlano() {
        PlanoDeVoo p = c.plano(c.goa, "POA", "CWB", as(20, 0));
        p.incluirTrecho(c.sobrevoo("R1", 30_000, as(20, 0)));
        p.incluirTrecho(c.pouso("R4", 30_000, as(20, 26), 7, 30));
        assertThrows(RegraDeNegocioException.class, () -> AprovacaoEfetivada.de(p));
        c.aprovado(p);

        AprovacaoEfetivada evento = AprovacaoEfetivada.de(p);
        assertEquals(AprovacaoEfetivada.idDoEvento(p.getId()), evento.eventoId());
        assertEquals(evento.eventoId(), AprovacaoEfetivada.de(p).eventoId());
        assertEquals("ana", evento.criador());
        assertEquals(2, evento.trechos().size());
        assertEquals("SOBREVOO", evento.trechos().get(0).aoChegar());
        assertEquals(Integer.valueOf(7), evento.trechos().get(1).vagaNumero());
        assertEquals(as(20, 44), evento.chegadaPrevista());
    }
}
