package br.com.planosdevoo.registro;

import br.com.planosdevoo.registro.domain.model.ConteudoInvalidoException;
import br.com.planosdevoo.registro.domain.ports.in.usecases.RegistrarAprovacaoCommand;
import br.com.planosdevoo.registro.infra.adapters.in.mensageria.TradutorDaMensagem;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Leitura do contrato v1 (exemplo idêntico ao de docs/contratos/mensagem-plano-aprovado.md). */
class TradutorDaMensagemTest {

    static final String EXEMPLO = """
            {"versaoContrato":1,"tipo":"PlanoAprovado","eventoId":"6f1d3a52-6e8b-3c1e-9f3a-1b2c3d4e5f60","planoId":13,
             "aprovadoEm":"2026-12-01T15:00:00Z","criador":"ana","piloto":{"id":1,"nome":"Ana Souza"},
             "aeronave":{"prefixo":"PR-GOA","categoria":"PASSAGEIROS","velocidadeCruzeiroKmh":840.0,"autonomiaKm":5400.0,
                         "companhiaAerea":"GOL","empresaManutencao":null,"capacidadePassageiros":186,"capacidadeCargaToneladas":null},
             "origem":"POA","destino":"CWB","partidaPrevista":"2027-01-15T20:00:00","chegadaPrevista":"2027-01-15T20:44:00",
             "trechos":[
               {"ordem":1,"aerovia":{"id":"R1","origem":"POA","destino":"FLN","distanciaKm":363.0},"altitudePes":30000,
                "entradaPrevista":"2027-01-15T20:00:00","chegadaPrevista":"2027-01-15T20:26:00","aoChegar":"SOBREVOO","vaga":null,"permanenciaMin":null},
               {"ordem":2,"aerovia":{"id":"R4","origem":"FLN","destino":"CWB","distanciaKm":245.0},"altitudePes":30000,
                "entradaPrevista":"2027-01-15T20:26:00","chegadaPrevista":"2027-01-15T20:44:00","aoChegar":"POUSO","vaga":{"aeroporto":"CWB","numero":7},"permanenciaMin":30}],
             "campoFuturo":"ignorado"}
            """;

    private final TradutorDaMensagem tradutor = new TradutorDaMensagem(new ObjectMapper());

    @Test
    void leOContratoV1EGuardaOConteudoOriginal() {
        RegistrarAprovacaoCommand c = tradutor.paraComando(EXEMPLO);
        assertEquals(Long.valueOf(13), c.planoId());
        assertEquals(1, c.versaoContrato());
        assertEquals("Ana Souza", c.piloto());
        assertEquals("PR-GOA", c.aeronave());
        assertEquals(2, c.quantidadeTrechos());
        assertEquals(EXEMPLO, c.conteudo());
    }

    @Test
    void mensagemMalformadaEhConteudoInvalido() {
        assertThrows(ConteudoInvalidoException.class, () -> tradutor.paraComando("não é json"));
        assertThrows(ConteudoInvalidoException.class, () -> tradutor.paraComando("{\"planoId\":1}"));
        assertThrows(ConteudoInvalidoException.class,
                () -> tradutor.paraComando(EXEMPLO.replace("\"eventoId\":\"6f1d3a52-6e8b-3c1e-9f3a-1b2c3d4e5f60\"", "\"eventoId\":\"xyz\"")));
    }
}
