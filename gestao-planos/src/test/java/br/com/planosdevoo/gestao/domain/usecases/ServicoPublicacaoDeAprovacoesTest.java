package br.com.planosdevoo.gestao.domain.usecases;

import br.com.planosdevoo.gestao.Cenario;
import br.com.planosdevoo.gestao.domain.model.comum.OperacaoNaoPermitidaException;
import br.com.planosdevoo.gestao.domain.model.eventos.AprovacaoEfetivada;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.impl.ServicoPublicacaoDeAprovacoes;
import org.junit.jupiter.api.Test;

import static br.com.planosdevoo.gestao.Cenario.as;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Comunicação dos planos já aprovados (carga inicial), reenvio e conteúdo do evento. */
class ServicoPublicacaoDeAprovacoesTest {

    private final Cenario c = new Cenario();
    private final ServicoPublicacaoDeAprovacoes servico =
            new ServicoPublicacaoDeAprovacoes(c.planos, c.publicador, c.unidadeDeTrabalho);

    private PlanoDeVoo aprovado(int hora) {
        PlanoDeVoo p = c.plano(c.goa, "POA", "CWB", as(hora, 0));
        p.incluirTrecho(c.sobrevoo("R1", 30_000, as(hora, 0)));
        p.incluirTrecho(c.pouso("R4", 30_000, as(hora, 26), 7, 30));
        return c.planos.salvar(c.aprovado(p));
    }

    @Test
    void planosJaAprovadosECanceladosSaoComunicados_eRepetirNaoDuplica() {
        aprovado(8);
        PlanoDeVoo cancelado = aprovado(12);
        cancelado.cancelar(Cenario.AGORA);
        c.planos.salvar(cancelado);
        c.plano(c.goa, "POA", "CWB", as(16, 0)); // rascunho: não é comunicado

        assertEquals(2, servico.publicarAprovacoesExistentes());
        assertEquals(2, servico.publicarAprovacoesExistentes()); // nova inicialização
        assertEquals(2, c.publicador.registrados.size());
        assertEquals(2, servico.publicacoes().size());
    }

    @Test
    void reenvioMantemOMesmoEventoESoValeParaPlanoAprovado() {
        PlanoDeVoo p = aprovado(8);
        servico.publicarAprovacoesExistentes();
        assertEquals(1, servico.reenviar(p.getId()).reenvios());
        assertEquals(AprovacaoEfetivada.idDoEvento(p.getId()), servico.reenviar(p.getId()).eventoId());
        assertEquals(1, c.publicador.registrados.size());

        PlanoDeVoo rascunho = c.plano(c.goa, "POA", "CWB", as(16, 0));
        assertThrows(OperacaoNaoPermitidaException.class, () -> servico.reenviar(rascunho.getId()));
    }

    @Test
    void eventoLevaAsCaracteristicasDaAeronave() {
        AprovacaoEfetivada.AeronaveAprovada a = AprovacaoEfetivada.de(aprovado(8)).aeronave();
        assertEquals("GOL", a.companhiaAerea());
        assertEquals(Integer.valueOf(186), a.capacidadePassageiros());
        assertNull(a.capacidadeCargaToneladas());
        assertNull(a.empresaManutencao());
    }
}
