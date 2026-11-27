package br.com.planosdevoo.gestao.domain.model;

import br.com.planosdevoo.gestao.Cenario;
import br.com.planosdevoo.gestao.domain.model.comum.CadastroIndisponivelException;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDaAerovia;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDoAeroporto;
import br.com.planosdevoo.gestao.domain.model.validacao.ResultadoValidacao;
import org.junit.jupiter.api.Test;

import java.util.List;

import static br.com.planosdevoo.gestao.Cenario.AGORA;
import static br.com.planosdevoo.gestao.Cenario.as;
import static br.com.planosdevoo.gestao.domain.model.validacao.ValidadorDePlano.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidadorDePlanoTest {

    private final Cenario c = new Cenario();

    private ResultadoValidacao validar(PlanoDeVoo p) {
        return c.validador.validar(p, AGORA);
    }

    private PlanoDeVoo poaCwbValido() {
        PlanoDeVoo p = c.plano(c.goa, "POA", "CWB", as(20, 0));
        p.incluirTrecho(c.sobrevoo("R1", 30_000, as(20, 0)));
        p.incluirTrecho(c.pouso("R4", 30_000, as(20, 26), 1, 30));
        return p;
    }

    @Test
    void planoCoerenteEhValido() {
        ResultadoValidacao r = validar(poaCwbValido());
        assertTrue(r.valido(), () -> r.violacoes().toString());
        assertEquals(2, r.recursosNecessarios().altitudes().size());
        assertTrue(c.reservas.todas.isEmpty(), "validar não reserva");
    }

    @Test
    void percursoDescontinuoEHorarioIncompativel() {
        PlanoDeVoo p = c.plano(c.azu, "POA", "GRU", as(21, 0));
        p.incluirTrecho(c.sobrevoo("R1", 30_000, as(21, 0)));
        p.incluirTrecho(c.pouso("R6", 30_000, as(21, 10), 1, 30));
        ResultadoValidacao r = validar(p);
        assertTrue(r.violou(PERCURSO_DESCONTINUO));
        assertTrue(r.violou(HORARIO_INCOMPATIVEL));
    }

    @Test
    void destinoFinalExigePousoEVooTerminaNoMesmoDia() {
        PlanoDeVoo semPouso = c.plano(c.goa, "POA", "FLN", as(20, 0));
        semPouso.incluirTrecho(c.sobrevoo("R1", 30_000, as(20, 0)));
        assertTrue(validar(semPouso).violou(POUSO_FINAL_OBRIGATORIO));

        PlanoDeVoo atravessa = c.plano(c.goa, "POA", "GRU", as(23, 30));
        atravessa.incluirTrecho(c.pouso("R2", 30_000, as(23, 30), 1, 60));
        assertTrue(validar(atravessa).violou(LIMITE_DIARIO));
    }

    @Test
    void restricoesDaAeronaveEAutonomia() {
        PlanoDeVoo particularAlto = c.plano(c.jet, "POA", "FLN", as(20, 0));
        particularAlto.incluirTrecho(c.pouso("R1", 30_000, as(20, 0), 1, 30));
        assertTrue(validar(particularAlto).violou(OPERACAO_NAO_PERMITIDA));

        PlanoDeVoo curto = c.plano(c.lev, "POA", "GRU", as(20, 0));
        curto.incluirTrecho(c.pouso("R2", 26_000, as(20, 0), 1, 30));
        assertTrue(validar(curto).violou(AUTONOMIA_INSUFICIENTE));
    }

    @Test
    void conflitosDeAltitudeEDeVaga() {
        PlanoDeVoo existente = c.plano(c.azu, "POA", "FLN", as(19, 50));
        existente.incluirTrecho(c.pouso("R1", 30_000, as(19, 50), 9, 30));
        c.aprovado(existente);
        assertTrue(validar(poaCwbValido()).violou(ALTITUDE_INDISPONIVEL));

        Cenario outro = new Cenario();
        PlanoDeVoo ocupaVaga = outro.plano(outro.azu, "FLN", "CWB", as(20, 30));
        ocupaVaga.incluirTrecho(outro.pouso("R4", 33_000, as(20, 30), 1, 60));
        outro.aprovado(ocupaVaga);
        PlanoDeVoo p = outro.plano(outro.goa, "POA", "CWB", as(20, 0));
        p.incluirTrecho(outro.sobrevoo("R1", 30_000, as(20, 0)));
        p.incluirTrecho(outro.pouso("R4", 30_000, as(20, 26), 1, 30));
        ResultadoValidacao r = outro.validador.validar(p, AGORA);
        assertTrue(r.violou(VAGA_INDISPONIVEL));
        assertFalse(r.violou(ALTITUDE_INDISPONIVEL));
    }

    @Test
    void validacaoConfereOsDadosAtuaisDoCadastroDaRede() {
        PlanoDeVoo p = poaCwbValido();
        c.cadastro.aerovias.remove("R4");
        c.cadastro.aeroportos.put("CWB", new DadosDoAeroporto("CWB", "CWB", List.of(2, 3)));
        ResultadoValidacao r = validar(p);
        assertTrue(r.violou(AEROVIA_INEXISTENTE));
        assertTrue(r.violou(VAGA_INEXISTENTE));

        c.cadastro.aerovias.put("R1", new DadosDaAerovia("R1", "POA", "FLN", 400));
        assertTrue(validar(p).violou(AEROVIA_DIVERGENTE));
    }

    @Test
    void cadastroIndisponivelInterrompeAValidacao() {
        PlanoDeVoo p = poaCwbValido();
        c.cadastro.indisponivel = true;
        assertThrows(CadastroIndisponivelException.class, () -> validar(p));
    }
}
