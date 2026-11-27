package br.com.planosdevoo.gestao.domain.usecases;

import br.com.planosdevoo.gestao.Cenario;
import br.com.planosdevoo.gestao.domain.model.comum.AcessoNegadoException;
import br.com.planosdevoo.gestao.domain.model.comum.CadastroIndisponivelException;
import br.com.planosdevoo.gestao.domain.model.comum.RecursoNaoEncontradoException;
import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.AoChegarCommand;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.DadosDoPlanoCommand;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.TipoPassagem;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.TrechoCommand;
import org.junit.jupiter.api.Test;

import static br.com.planosdevoo.gestao.Cenario.as;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Elaboração do plano usando o cadastro da rede pela porta de saída (aqui, em memória). */
class ServicoPlanosTest {

    private final Cenario c = new Cenario();

    private PlanoDeVoo criar(String origem, String destino) {
        return c.servicoPlanos.criar(new DadosDoPlanoCommand(c.piloto.getId(), "PR-GOA", origem, destino, as(20, 0)), "ana");
    }

    @Test
    void criaPlanoComAeroportosDoCadastroEOPertenceAoUsuario() {
        PlanoDeVoo p = criar("POA", "CWB");
        assertEquals("ana", p.getCriador());
        assertThrows(RecursoNaoEncontradoException.class, () -> criar("POA", "XYZ"));
    }

    @Test
    void incluiTrechoComDadosDaAeroviaObtidosDoCadastro() {
        PlanoDeVoo p = criar("POA", "CWB");
        PlanoDeVoo comTrecho = c.servicoPlanos.incluir(p.getId(),
                new TrechoCommand("R1", 30_000, as(20, 0), new AoChegarCommand(TipoPassagem.SOBREVOO, null, null)), "ana");
        assertEquals(363.0, comTrecho.trecho(1).getAerovia().distanciaKm(), 1e-9);
        assertThrows(RecursoNaoEncontradoException.class, () -> c.servicoPlanos.incluir(p.getId(),
                new TrechoCommand("R99", 30_000, as(20, 0), new AoChegarCommand(TipoPassagem.SOBREVOO, null, null)), "ana"));
        assertThrows(RegraDeNegocioException.class, () -> c.servicoPlanos.incluir(p.getId(),
                new TrechoCommand("R4", 30_000, as(20, 26), new AoChegarCommand(TipoPassagem.POUSO, 99, 30)), "ana"));
    }

    @Test
    void somenteOCriadorAlteraOPlano() {
        PlanoDeVoo p = criar("POA", "CWB");
        assertThrows(AcessoNegadoException.class, () -> c.servicoPlanos.abandonar(p.getId(), "bruno"));
        assertThrows(AcessoNegadoException.class, () -> c.servicoPlanos.incluir(p.getId(),
                new TrechoCommand("R1", 30_000, as(20, 0), new AoChegarCommand(TipoPassagem.SOBREVOO, null, null)), "bruno"));
    }

    @Test
    void cadastroIndisponivelEhDiferenteDeNaoEncontrado() {
        PlanoDeVoo p = criar("POA", "CWB");
        c.cadastro.indisponivel = true;
        assertThrows(CadastroIndisponivelException.class, () -> c.servicoPlanos.incluir(p.getId(),
                new TrechoCommand("R1", 30_000, as(20, 0), new AoChegarCommand(TipoPassagem.SOBREVOO, null, null)), "ana"));
        assertEquals(0, p.getPercurso().size());
    }
}
