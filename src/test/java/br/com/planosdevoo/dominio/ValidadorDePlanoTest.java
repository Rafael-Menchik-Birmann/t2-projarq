package br.com.planosdevoo.dominio;

import br.com.planosdevoo.dominio.planos.PlanoDeVoo;
import br.com.planosdevoo.dominio.validacao.ResultadoValidacao;
import org.junit.jupiter.api.Test;

import static br.com.planosdevoo.dominio.Cenario.AGORA;
import static br.com.planosdevoo.dominio.Cenario.as;
import static br.com.planosdevoo.dominio.validacao.ValidadorDePlano.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidadorDePlanoTest {

    private final Cenario c = new Cenario();

    private ResultadoValidacao validar(PlanoDeVoo p) {
        return c.validador.validar(p, AGORA);
    }

    /** POA ─R1 (sobrevoo FLN)─> FLN ─R4 (pouso CWB)─> CWB com a GOL (840 km/h). */
    private PlanoDeVoo poaCwbValido() {
        PlanoDeVoo p = c.plano(c.goa, c.poa, c.cwb, as(20, 0));
        p.incluirTrecho(c.sobrevoo("R1", 30_000, as(20, 0)));
        p.incluirTrecho(c.pouso("R4", 30_000, as(20, 26), 1, 30));
        return p;
    }

    @Test
    void planoCoerenteEhValidoEInformaOsRecursosNecessarios() {
        ResultadoValidacao r = validar(poaCwbValido());
        assertTrue(r.valido(), () -> r.violacoes().toString());
        assertEquals(2, r.recursosNecessarios().altitudes().size());
        assertEquals(1, r.recursosNecessarios().vagas().size());
    }

    @Test
    void validarNaoReservaRecursos() {
        validar(poaCwbValido());
        assertTrue(c.reservas.todas.isEmpty());
    }

    @Test
    void planoSemTrechos() {
        assertTrue(validar(c.plano(c.goa, c.poa, c.cwb, as(20, 0))).violou(SEM_TRECHOS));
    }

    @Test
    void origemEDestinoIncoerentesComAsAerovias() {
        PlanoDeVoo p = c.plano(c.goa, c.fln, c.gru, as(20, 0));
        p.incluirTrecho(c.pouso("R1", 30_000, as(20, 0), 1, 30));   // R1 parte de POA e chega a FLN
        ResultadoValidacao r = validar(p);
        assertTrue(r.violou(ORIGEM_INCOERENTE));
        assertTrue(r.violou(DESTINO_INCOERENTE));
    }

    @Test
    void percursoDescontinuo() {
        PlanoDeVoo p = c.plano(c.goa, c.poa, c.gru, as(20, 0));
        p.incluirTrecho(c.sobrevoo("R1", 30_000, as(20, 0)));       // POA→FLN
        p.incluirTrecho(c.pouso("R6", 30_000, as(20, 26), 1, 30));  // CWB→GRU
        assertTrue(validar(p).violou(PERCURSO_DESCONTINUO));
    }

    @Test
    void entradaNaPrimeiraAeroviaDiferenteDaPartida() {
        PlanoDeVoo p = c.plano(c.goa, c.poa, c.fln, as(20, 0));
        p.incluirTrecho(c.pouso("R1", 30_000, as(20, 5), 1, 30));
        assertTrue(validar(p).violou(ENTRADA_DIFERENTE_DA_PARTIDA));
    }

    @Test
    void horarioIncompativelComADuracaoCalculadaAposSobrevoo() {
        PlanoDeVoo p = c.plano(c.goa, c.poa, c.cwb, as(20, 0));
        p.incluirTrecho(c.sobrevoo("R1", 30_000, as(20, 0)));
        p.incluirTrecho(c.pouso("R4", 30_000, as(20, 20), 1, 30));  // esperado 20:26
        ResultadoValidacao r = validar(p);
        assertTrue(r.violou(HORARIO_INCOMPATIVEL));
        assertTrue(r.violacoes().get(0).mensagem().contains("2027-01-15 20:26"));
    }

    @Test
    void aposPousoIntermediarioAEntradaDeveSerChegadaMaisPermanencia() {
        PlanoDeVoo p = c.plano(c.goa, c.poa, c.cwb, as(20, 0));
        p.incluirTrecho(c.pouso("R1", 30_000, as(20, 0), 1, 30));
        p.incluirTrecho(c.pouso("R4", 30_000, as(20, 26), 1, 30));  // esperado 20:56
        assertTrue(validar(p).violou(HORARIO_INCOMPATIVEL));

        p.alterarTrecho(2, c.pouso("R4", 30_000, as(20, 56), 1, 30));
        assertTrue(validar(p).valido());
    }

    @Test
    void destinoFinalExigePouso() {
        PlanoDeVoo p = c.plano(c.goa, c.poa, c.fln, as(20, 0));
        p.incluirTrecho(c.sobrevoo("R1", 30_000, as(20, 0)));
        assertTrue(validar(p).violou(POUSO_FINAL_OBRIGATORIO));
    }

    @Test
    void vooDeveTerminarNoMesmoDia_masAPermanenciaFinalPodeAtravessarAMeiaNoite() {
        PlanoDeVoo atravessa = c.plano(c.goa, c.poa, c.gru, as(23, 30));
        atravessa.incluirTrecho(c.pouso("R2", 30_000, as(23, 30), 1, 60));   // chega 00:32 do dia seguinte
        assertTrue(validar(atravessa).violou(LIMITE_DIARIO));

        PlanoDeVoo permanencia = c.plano(c.goa, c.poa, c.fln, as(23, 0));
        permanencia.incluirTrecho(c.pouso("R1", 30_000, as(23, 0), 1, 120)); // chega 23:26, fica até 01:26
        ResultadoValidacao r = validar(permanencia);
        assertTrue(r.valido(), () -> r.violacoes().toString());
        assertEquals(3, r.recursosNecessarios().vagas().get(0).slots().size());
    }

    @Test
    void partidaJaOcorrida() {
        PlanoDeVoo p = poaCwbValido();
        assertTrue(c.validador.validar(p, as(21, 0)).violou(PARTIDA_NO_PASSADO));
    }

    @Test
    void restricoesDeOperacaoDaCategoria() {
        PlanoDeVoo particularAlto = c.plano(c.jet, c.poa, c.fln, as(20, 0));
        particularAlto.incluirTrecho(c.pouso("R1", 30_000, as(20, 0), 1, 30));
        assertTrue(validar(particularAlto).violou(OPERACAO_NAO_PERMITIDA));

        PlanoDeVoo passageirosBaixo = c.plano(c.goa, c.poa, c.fln, as(20, 0));
        passageirosBaixo.incluirTrecho(c.pouso("R1", 26_000, as(20, 0), 1, 30));
        assertTrue(validar(passageirosBaixo).violou(OPERACAO_NAO_PERMITIDA));

        PlanoDeVoo cargaDeDia = c.plano(c.ltm, c.poa, c.fln, as(8, 0));
        cargaDeDia.incluirTrecho(c.pouso("R1", 26_000, as(8, 0), 1, 30));
        assertTrue(validar(cargaDeDia).violou(OPERACAO_NAO_PERMITIDA));

        PlanoDeVoo cargaAs0540 = c.plano(c.ltm, c.poa, c.fln, as(5, 40));   // 26 min → 06:06
        cargaAs0540.incluirTrecho(c.pouso("R1", 26_000, as(5, 40), 1, 30));
        assertTrue(validar(cargaAs0540).violou(OPERACAO_NAO_PERMITIDA));
    }

    @Test
    void autonomia_sobrevoosAcumulam_pousosReabastecem() {
        // PT-LEV: autonomia 900 km → limite 765 km
        PlanoDeVoo direto = c.plano(c.lev, c.poa, c.gru, as(20, 0));
        direto.incluirTrecho(c.pouso("R2", 26_000, as(20, 0), 1, 30));            // 865 km
        assertTrue(validar(direto).violou(AUTONOMIA_INSUFICIENTE));

        PlanoDeVoo sobrevoando = c.plano(c.lev, c.poa, c.gru, as(20, 0));
        sobrevoando.incluirTrecho(c.sobrevoo("R1", 26_000, as(20, 0)));           // 363 (20:37)
        sobrevoando.incluirTrecho(c.sobrevoo("R4", 26_000, as(20, 37)));          // 608 (21:02)
        sobrevoando.incluirTrecho(c.pouso("R6", 26_000, as(21, 2), 1, 30));       // 968 > 765
        ResultadoValidacao r = validar(sobrevoando);
        assertTrue(r.violou(AUTONOMIA_INSUFICIENTE));
        assertEquals(Integer.valueOf(3), r.violacoes().stream().filter(v -> v.codigo().equals(AUTONOMIA_INSUFICIENTE)).findFirst().orElseThrow().trecho());

        PlanoDeVoo comPouso = c.plano(c.lev, c.poa, c.gru, as(20, 0));
        comPouso.incluirTrecho(c.pouso("R1", 26_000, as(20, 0), 3, 30));          // 363, reabastece
        comPouso.incluirTrecho(c.sobrevoo("R4", 26_000, as(21, 7)));              // 245
        comPouso.incluirTrecho(c.pouso("R6", 26_000, as(21, 32), 1, 30));         // 605 ≤ 765
        ResultadoValidacao ok = validar(comPouso);
        assertTrue(ok.valido(), () -> ok.violacoes().toString());
    }

    @Test
    void conflitoDeAltitudeComPlanoJaAprovado() {
        PlanoDeVoo existente = c.plano(c.azu, c.poa, c.fln, as(19, 50));
        existente.incluirTrecho(c.pouso("R1", 30_000, as(19, 50), 9, 30));       // R1/30000 slots 19h e 20h
        c.aprovado(existente);

        ResultadoValidacao r = validar(poaCwbValido());                         // R1/30000 às 20:00–20:26
        assertTrue(r.violou(ALTITUDE_INDISPONIVEL));
        assertFalse(r.violou(VAGA_INDISPONIVEL));
    }

    @Test
    void conflitoDeVagaComPlanoJaAprovado() {
        PlanoDeVoo existente = c.plano(c.azu, c.fln, c.cwb, as(20, 30));
        existente.incluirTrecho(c.pouso("R4", 33_000, as(20, 30), 1, 60));        // CWB vaga 1 das 20:48 às 21:48
        c.aprovado(existente);

        ResultadoValidacao r = validar(poaCwbValido());                         // CWB vaga 1 das 20:44 às 21:14
        assertTrue(r.violou(VAGA_INDISPONIVEL));
        assertFalse(r.violou(ALTITUDE_INDISPONIVEL));
    }
}
