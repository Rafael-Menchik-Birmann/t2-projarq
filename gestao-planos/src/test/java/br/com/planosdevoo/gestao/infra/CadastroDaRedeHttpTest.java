package br.com.planosdevoo.gestao.infra;

import br.com.planosdevoo.gestao.domain.model.comum.CadastroIndisponivelException;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDaAerovia;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDoAeroporto;
import br.com.planosdevoo.gestao.infra.adapters.out.rede.CadastroDaRedeHttp;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Adaptador HTTP do cadastro contra um servidor simulado: mapeamento, 404 e indisponibilidade. */
class CadastroDaRedeHttpTest {

    private final RestClient.Builder builder = RestClient.builder().baseUrl("http://cadastro-rede");
    private final MockRestServiceServer servidor = MockRestServiceServer.bindTo(builder).build();
    private final CadastroDaRedeHttp cadastro = new CadastroDaRedeHttp(builder.build());

    @Test
    void aeroviaEncontradaEhConvertidaParaOValueObjectDoDominio() {
        servidor.expect(requestTo("http://cadastro-rede/api/aerovias/R1")).andRespond(withSuccess(
                "{\"id\":\"R1\",\"origem\":\"POA\",\"destino\":\"FLN\",\"distanciaKm\":363.0,\"extra\":1}", MediaType.APPLICATION_JSON));
        assertEquals(Optional.of(new DadosDaAerovia("R1", "POA", "FLN", 363)), cadastro.aerovia("R1"));
        servidor.verify();
    }

    @Test
    void aeroportoComSuasVagasCadastradas() {
        servidor.expect(requestTo("http://cadastro-rede/api/aeroportos/FLN")).andRespond(withSuccess(
                "{\"codigo\":\"FLN\",\"nome\":\"Florianópolis\",\"quantidadeVagas\":2}", MediaType.APPLICATION_JSON));
        servidor.expect(requestTo("http://cadastro-rede/api/aeroportos/FLN/vagas")).andRespond(withSuccess(
                "[{\"aeroporto\":\"FLN\",\"numero\":1,\"identificador\":\"FLN-01\"},{\"aeroporto\":\"FLN\",\"numero\":2,\"identificador\":\"FLN-02\"}]",
                MediaType.APPLICATION_JSON));
        DadosDoAeroporto fln = cadastro.aeroporto("FLN").orElseThrow();
        assertEquals(2, fln.vagas().size());
        assertTrue(fln.possuiVaga(2));
    }

    @Test
    void naoEncontradoEhOptionalVazio() {
        servidor.expect(requestTo("http://cadastro-rede/api/aerovias/R99")).andRespond(withStatus(HttpStatus.NOT_FOUND));
        assertTrue(cadastro.aerovia("R99").isEmpty());
    }

    @Test
    void falhaDoServidorEhIndisponibilidadeENaoNaoEncontrado() {
        servidor.expect(requestTo("http://cadastro-rede/api/aerovias/R1")).andRespond(withServerError());
        assertThrows(CadastroIndisponivelException.class, () -> cadastro.aerovia("R1"));
        servidor.reset();
        servidor.expect(requestTo("http://cadastro-rede/api/aerovias")).andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
        assertThrows(CadastroIndisponivelException.class, cadastro::aerovias);
    }
}
