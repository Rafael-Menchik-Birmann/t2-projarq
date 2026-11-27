package br.com.planosdevoo.gestao.domain.usecases;

import br.com.planosdevoo.gestao.Cenario;
import br.com.planosdevoo.gestao.domain.model.comum.AcessoNegadoException;
import br.com.planosdevoo.gestao.domain.model.comum.CadastroIndisponivelException;
import br.com.planosdevoo.gestao.domain.model.comum.ConflitoDeReservaException;
import br.com.planosdevoo.gestao.domain.model.comum.OperacaoNaoPermitidaException;
import br.com.planosdevoo.gestao.domain.model.comum.PlanoInvalidoException;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ReservaAerovia;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.planos.SituacaoPlano;
import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.tempo.SlotHorario;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.ResultadoAprovacao;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.ResultadoCancelamento;
import org.junit.jupiter.api.Test;

import java.util.List;

import static br.com.planosdevoo.gestao.Cenario.as;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Casos de uso de validação, aprovação e cancelamento, com todas as portas de saída em memória. */
class ServicoAprovacaoTest {

    private final Cenario c = new Cenario();

    private PlanoDeVoo planoValido() {
        PlanoDeVoo p = c.plano(c.goa, "POA", "CWB", as(20, 0));
        p.incluirTrecho(c.sobrevoo("R1", 30_000, as(20, 0)));
        p.incluirTrecho(c.pouso("R4", 30_000, as(20, 26), 7, 30));
        return p;
    }

    @Test
    void validarNaoReservaNemPublica() {
        PlanoDeVoo p = planoValido();
        assertTrue(c.servicoAprovacao.validar(p.getId(), "ana").valido());
        assertTrue(c.reservas.todas.isEmpty());
        assertTrue(c.publicador.registrados.isEmpty());
    }

    @Test
    void aprovacaoEfetivaReservasMudaSituacaoERegistraOEvento() {
        PlanoDeVoo p = planoValido();
        ResultadoAprovacao r = c.servicoAprovacao.aprovar(p.getId(), "ana");
        assertEquals(SituacaoPlano.APROVADO, r.plano().getSituacao());
        assertEquals(4, r.reservasEfetivadas());
        assertEquals(4, c.reservas.todas.size());
        assertEquals(1, c.publicador.registrados.size());
        assertEquals(p.getId(), c.publicador.registrados.get(0).planoId());
        assertTrue(r.plano().getAprovadoEm() != null);
    }

    @Test
    void somenteOCriadorAprova() {
        PlanoDeVoo p = planoValido();
        assertThrows(AcessoNegadoException.class, () -> c.servicoAprovacao.aprovar(p.getId(), "bruno"));
        assertThrows(AcessoNegadoException.class, () -> c.servicoAprovacao.validar(p.getId(), "bruno"));
        assertEquals(SituacaoPlano.EM_EDICAO, p.getSituacao());
        assertTrue(c.reservas.todas.isEmpty());
    }

    @Test
    void aprovacaoMalsucedidaNaoReservaNemPublica() {
        PlanoDeVoo p = c.plano(c.jet, "POA", "FLN", as(20, 0));
        p.incluirTrecho(c.pouso("R1", 30_000, as(20, 0), 3, 30));   // particular a 30.000 pés
        PlanoInvalidoException e = assertThrows(PlanoInvalidoException.class, () -> c.servicoAprovacao.aprovar(p.getId(), "ana"));
        assertTrue(e.getResultado().violou("OPERACAO_NAO_PERMITIDA"));
        assertEquals(SituacaoPlano.EM_EDICAO, p.getSituacao());
        assertTrue(c.reservas.todas.isEmpty());
        assertTrue(c.publicador.registrados.isEmpty());
    }

    @Test
    void conflitoConcorrenteDesfazReservasParciais() {
        PlanoDeVoo p = planoValido();
        // entre a validação e a gravação, outro plano reserva R4 a 30.000 pés no slot das 20h
        c.reservas.aoSalvar = () -> c.reservas.todas.add(
                new ReservaAerovia(999L, new SlotHorario(as(20, 0)), "R4", Altitude.de(30_000)));
        assertThrows(ConflitoDeReservaException.class, () -> c.servicoAprovacao.aprovar(p.getId(), "ana"));
        // a reserva de R1 chegou a ser gravada antes do conflito, mas a unidade de trabalho a desfez
        assertTrue(c.reservas.todas.stream().noneMatch(r -> p.getId().equals(r.planoId())));
        assertEquals(1, c.unidadeDeTrabalho.desfeitas);
        assertEquals(SituacaoPlano.EM_EDICAO, c.planos.porId(p.getId()).orElseThrow().getSituacao());
        assertTrue(c.publicador.registrados.isEmpty());
    }

    @Test
    void cadastroIndisponivelImpedeAAprovacao() {
        PlanoDeVoo p = planoValido();
        c.cadastro.indisponivel = true;
        assertThrows(CadastroIndisponivelException.class, () -> c.servicoAprovacao.aprovar(p.getId(), "ana"));
        assertEquals(SituacaoPlano.EM_EDICAO, p.getSituacao());
        assertTrue(c.reservas.todas.isEmpty());
        assertTrue(c.publicador.registrados.isEmpty());
    }

    @Test
    void cancelamentoLiberaReservasMasNaoApagaOEventoDeAprovacao() {
        PlanoDeVoo p = planoValido();
        c.servicoAprovacao.aprovar(p.getId(), "ana");
        ResultadoCancelamento r = c.servicoAprovacao.cancelar(p.getId(), "ana");
        assertEquals(SituacaoPlano.CANCELADO, r.plano().getSituacao());
        assertEquals(4, r.reservasLiberadas());
        assertTrue(c.reservas.todas.isEmpty());
        assertEquals(1, c.publicador.registrados.size());
    }

    @Test
    void planoJaExecutadoNaoPodeSerCancelado() {
        PlanoDeVoo p = planoValido();
        c.servicoAprovacao.aprovar(p.getId(), "ana");
        Cenario depois = new Cenario();
        PlanoDeVoo copia = depois.planos.salvar(PlanoDeVoo.reconstituir(p.getId(), "ana", p.getPiloto(), p.getAeronave(),
                "POA", "CWB", as(20, 0), SituacaoPlano.APROVADO, p.getAprovadoEm(), List.copyOf(p.getPercurso())));
        assertTrue(copia.foiExecutado(as(21, 0)));
        assertThrows(OperacaoNaoPermitidaException.class, () -> copia.cancelar(as(21, 0)));
    }
}
