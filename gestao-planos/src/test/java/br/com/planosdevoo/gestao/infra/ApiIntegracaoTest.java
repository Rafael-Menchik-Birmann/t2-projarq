package br.com.planosdevoo.gestao.infra;

import br.com.planosdevoo.gestao.domain.model.ocupacao.ControleDeOcupacao;
import br.com.planosdevoo.gestao.domain.model.ocupacao.NecessidadesDeRecursos;
import br.com.planosdevoo.gestao.domain.model.ocupacao.Reserva;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ReservaAerovia;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ReservaVaga;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.planos.SituacaoPlano;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioPlanos;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioReservas;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.UnidadeDeTrabalho;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integração de ponta a ponta da gestão: PostgreSQL real (Testcontainers), migrações Flyway com os dados
 * iniciais, segurança HTTP Basic e chamadas à API, seguindo o roteiro de demonstração (os testes
 * compartilham o banco). O cadastro da rede (outro serviço) é um stub em memória ligado à mesma porta.
 * "Agora" fixado em 2026-12-01 12:00. Requer Docker (sem Docker, é ignorado).
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(properties = {"app.relogio.agora=2026-12-01T12:00:00", "eureka.client.enabled=false",
        // sem broker neste teste: o outbox é verificado diretamente; o envio ao RabbitMQ é coberto por RetransmissorIntegracaoTest
        "app.outbox.retransmissor.habilitado=false", "management.health.rabbit.enabled=false"})
@AutoConfigureMockMvc
@Import(CadastroDaRedeDeTeste.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ApiIntegracaoTest {

    static final String D = "2027-01-15";

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper json;
    @Autowired
    UnidadeDeTrabalho unidadeDeTrabalho;
    @Autowired
    RepositorioPlanos planos;
    @Autowired
    RepositorioReservas reservas;
    @Autowired
    ControleDeOcupacao controle;
    @Autowired
    JdbcTemplate jdbc;

    /** Linhas do outbox (intenções de envio ao registro) do plano. */
    private int outbox(long planoId) {
        return jdbc.queryForObject("SELECT count(*) FROM outbox_aprovacao WHERE plano_id = ?", Integer.class, planoId);
    }

    private int outboxTotal() {
        return jdbc.queryForObject("SELECT count(*) FROM outbox_aprovacao", Integer.class);
    }

    @Test
    @Order(1)
    void dadosIniciais_ocupacaoDaDataDeReferenciaEReservasConsequenciaDosPlanos() throws Exception {
        // os 9 planos aprovados da carga inicial (8 APROVADO + 1 CANCELADO) têm a comunicação no outbox, e nenhum outro
        assertEquals(9, outboxTotal());
        assertEquals(1, outbox(9));
        assertEquals(0, outbox(10) + outbox(11) + outbox(12));
        mvc.perform(como("ana", get("/api/ocupacao").param("data", D)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeAerovias").value(8))
                .andExpect(jsonPath("$.aeroviasComOcupacao").value(7));
        unidadeDeTrabalho.consultar(() -> {
            for (PlanoDeVoo plano : planos.porSituacao(SituacaoPlano.APROVADO)) {
                assertEquals(chaves(controle.necessidadesDe(plano)), chaves(reservas.reservasDoPlano(plano.getId())),
                        "reservas do plano " + plano.getId());
            }
            return null;
        });
    }

    @Test
    @Order(2)
    void seguranca_semCredenciaisRecebe401() throws Exception {
        mvc.perform(get("/api/planos")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/planos").with(httpBasic("ana", "errada"))).andExpect(status().isUnauthorized());
    }

    @Test
    @Order(10)
    void ciclo_criarIncluirTrechosValidarAprovar_eSomenteOCriadorOpera() throws Exception {
        long id = criarPlano("ana", "PR-GOA", "POA", "CWB", D + "T20:00:00");
        incluirTrecho("ana", id, "R1", 30000, D + "T20:00:00", "{\"tipo\":\"SOBREVOO\"}").andExpect(status().isCreated());
        incluirTrecho("ana", id, "R4", 30000, D + "T20:26:00", pouso(7, 30))
                .andExpect(jsonPath("$.chegadaAoDestino").value(D + "T20:44:00"));

        mvc.perform(como("bruno", get("/api/planos/{id}/validacao", id))).andExpect(status().isForbidden());
        mvc.perform(como("ana", get("/api/planos/{id}/validacao", id))).andExpect(jsonPath("$.valido").value(true));
        assertEquals(0, outbox(id)); // validar não comunica nada
        assertTrue(altitudesLivres("R1", D + "T20:00:00", D + "T20:30:00").contains(30000));

        mvc.perform(como("bruno", post("/api/planos/{id}/aprovacao", id))).andExpect(status().isForbidden());
        mvc.perform(como("ana", post("/api/planos/{id}/aprovacao", id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plano.situacao").value("APROVADO"))
                .andExpect(jsonPath("$.reservasEfetivadas").value(4));
        assertEquals(1, outbox(id)); // aprovação efetivada → intenção de envio gravada na mesma transação
        assertFalse(altitudesLivres("R1", D + "T20:00:00", D + "T20:30:00").contains(30000));
        incluirTrecho("ana", id, "R6", 30000, D + "T21:14:00", pouso(1, 30)).andExpect(status().isConflict());
    }

    @Test
    @Order(20)
    void falhas_percursoHorarioAutonomiaConflitoERedeInexistente() throws Exception {
        long percurso = criarPlano("ana", "PR-AZU", "POA", "GRU", D + "T21:00:00");
        incluirTrecho("ana", percurso, "R1", 30000, D + "T21:00:00", "{\"tipo\":\"SOBREVOO\"}");
        incluirTrecho("ana", percurso, "R6", 30000, D + "T21:10:00", pouso(1, 30));
        String v = validar("ana", percurso);
        assertTrue(v.contains("PERCURSO_DESCONTINUO") && v.contains("HORARIO_INCOMPATIVEL"));
        mvc.perform(como("ana", post("/api/planos/{id}/aprovacao", percurso))).andExpect(status().isUnprocessableEntity());
        assertEquals(0, outbox(percurso)); // aprovação malsucedida não comunica nada

        long curto = criarPlano("ana", "PT-LEV", "POA", "GRU", D + "T21:00:00");
        incluirTrecho("ana", curto, "R2", 26000, D + "T21:00:00", pouso(3, 30));
        assertTrue(validar("ana", curto).contains("AUTONOMIA_INSUFICIENTE"));

        long conflito = criarPlano("ana", "PR-AZU", "POA", "GRU", D + "T08:30:00");
        incluirTrecho("ana", conflito, "R2", 30000, D + "T08:30:00", pouso(50, 30));
        assertTrue(validar("ana", conflito).contains("ALTITUDE_INDISPONIVEL"));
        incluirTrecho("ana", conflito, "R99", 30000, D + "T08:30:00", pouso(1, 30)).andExpect(status().isNotFound());
    }

    @Test
    @Order(30)
    void aprovacaoConsideraOMomento_semReservasParciais() throws Exception {
        assertTrue(validar("ana", 11).contains("\"valido\":true"));
        assertTrue(validar("bruno", 12).contains("\"valido\":true"));
        mvc.perform(como("ana", post("/api/planos/11/aprovacao"))).andExpect(status().isOk());
        mvc.perform(como("bruno", post("/api/planos/12/aprovacao")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.validacao.violacoes[0].codigo").value("ALTITUDE_INDISPONIVEL"));
        assertEquals(1, outbox(11));
        assertEquals(0, outbox(12));
        mvc.perform(como("bruno", get("/api/ocupacao/aeroportos/FLN/vagas-disponiveis")
                        .param("inicio", D + "T19:58:00").param("fim", D + "T20:28:00")))
                .andExpect(jsonPath("$.vagasOcupadas.length()").value(1));
    }

    @Test
    @Order(40)
    void cancelamentoEAbandono() throws Exception {
        mvc.perform(como("ana", post("/api/planos/1/cancelamento")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservasLiberadas").value(4));
        assertEquals(1, outbox(1)); // o cancelamento não apaga nem gera outra comunicação de aprovação
        assertTrue(altitudesLivres("R2", D + "T08:00:00", D + "T10:00:00").contains(30000));
        mvc.perform(como("bruno", post("/api/planos/8/cancelamento"))).andExpect(status().isConflict());
        mvc.perform(como("bruno", post("/api/planos/12/abandono"))).andExpect(jsonPath("$.situacao").value("ABANDONADO"));
        mvc.perform(como("ana", get("/api/planos").param("situacao", "CANCELADO"))).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @Order(50)
    void cadastroIndisponivel_naoAprovaComDadosQueNaoConseguiuObter() throws Exception {
        long id = criarPlano("ana", "PR-GOA", "POA", "FLN", D + "T22:00:00");
        incluirTrecho("ana", id, "R1", 31000, D + "T22:00:00", pouso(4, 30)).andExpect(status().isCreated());
        CadastroDaRedeDeTeste.CADASTRO.indisponivel = true;
        try {
            mvc.perform(como("ana", get("/api/planos/{id}/validacao", id))).andExpect(status().isServiceUnavailable());
            mvc.perform(como("ana", post("/api/planos/{id}/aprovacao", id)))
                    .andExpect(status().isServiceUnavailable())
                    .andExpect(jsonPath("$.dependencia").value("cadastro-rede"));
            mvc.perform(como("ana", get("/api/planos/{id}", id))).andExpect(jsonPath("$.situacao").value("EM_EDICAO"));
            assertEquals(0, outbox(id));
        } finally {
            CadastroDaRedeDeTeste.CADASTRO.indisponivel = false;
        }
        mvc.perform(como("ana", post("/api/planos/{id}/aprovacao", id))).andExpect(status().isOk());
        incluirTrecho("ana", criarPlano("ana", "PR-GOA", "POA", "FLN", D + "T23:00:00"), "R99", 30000, D + "T23:00:00", pouso(1, 30))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(60)
    void diagnosticoEReenvioDoOutbox() throws Exception {
        int total = outboxTotal();
        mvc.perform(como("carla", get("/api/operacao/publicacoes")))
                .andExpect(jsonPath("$.length()").value(total))
                .andExpect(jsonPath("$[0].estado").value("PENDENTE"));
        // o retransmissor está desligado neste teste: simula o confirm do broker para reenviar uma mensagem JÁ
        // PUBLICADA (caso do roteiro de demonstração), que precisa voltar a PENDENTE sem violar ck_outbox_publicada
        jdbc.update("UPDATE outbox_aprovacao SET estado = 'PUBLICADA', publicada_em = now() WHERE plano_id = 1");
        mvc.perform(como("carla", post("/api/operacao/publicacoes/1/reenvio")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reenvios").value(1))
                .andExpect(jsonPath("$.estado").value("PENDENTE"))
                .andExpect(jsonPath("$.publicadaEm").doesNotExist());
        mvc.perform(como("carla", post("/api/operacao/publicacoes/12/reenvio"))).andExpect(status().isConflict());
        assertEquals(total, outboxTotal()); // reenvio reaproveita a mesma linha (mesmo eventoId)
    }

    // ------------------------------------------------------------------ auxiliares

    private static MockHttpServletRequestBuilder como(String usuario, MockHttpServletRequestBuilder requisicao) {
        return requisicao.with(httpBasic(usuario, usuario + "123"));
    }

    private long criarPlano(String usuario, String aeronave, String origem, String destino, String partida) throws Exception {
        String corpo = """
                {"pilotoId": 1, "aeronave": "%s", "origem": "%s", "destino": "%s", "partidaPrevista": "%s"}
                """.formatted(aeronave, origem, destino, partida);
        String resposta = mvc.perform(como(usuario, post("/api/planos")).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(resposta).get("id").asLong();
    }

    private ResultActions incluirTrecho(String usuario, long plano, String aerovia, int altitude, String entrada, String aoChegar)
            throws Exception {
        String corpo = """
                {"aerovia": "%s", "altitudePes": %d, "entradaPrevista": "%s", "aoChegar": %s}
                """.formatted(aerovia, altitude, entrada, aoChegar);
        return mvc.perform(como(usuario, post("/api/planos/{id}/trechos", plano)).contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    private static String pouso(int vaga, int permanencia) {
        return "{\"tipo\":\"POUSO\",\"vaga\":%d,\"permanenciaMin\":%d}".formatted(vaga, permanencia);
    }

    private String validar(String usuario, long plano) throws Exception {
        return mvc.perform(como(usuario, get("/api/planos/{id}/validacao", plano)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private Set<Integer> altitudesLivres(String aerovia, String inicio, String fim) throws Exception {
        String resposta = mvc.perform(como("ana", get("/api/ocupacao/aerovias/{a}/altitudes-disponiveis", aerovia)
                        .param("inicio", inicio).param("fim", fim)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        Set<Integer> livres = new TreeSet<>();
        for (JsonNode n : json.readTree(resposta).get("altitudesDisponiveis")) {
            livres.add(n.asInt());
        }
        return livres;
    }

    private static Set<String> chaves(NecessidadesDeRecursos n) {
        Set<String> chaves = new TreeSet<>();
        n.altitudes().forEach(u -> u.slots().forEach(s -> chaves.add("A|" + u.aeroviaId() + "|" + u.altitude().pes() + "|" + s.inicio())));
        n.vagas().forEach(u -> u.slots().forEach(s -> chaves.add("V|" + u.vaga() + "|" + s.inicio())));
        return chaves;
    }

    private static Set<String> chaves(List<Reserva> lista) {
        Set<String> chaves = new TreeSet<>();
        for (Reserva r : lista) {
            switch (r) {
                case ReservaAerovia a -> chaves.add("A|" + a.aeroviaId() + "|" + a.altitude().pes() + "|" + r.slot().inicio());
                case ReservaVaga v -> chaves.add("V|" + v.vaga() + "|" + r.slot().inicio());
            }
        }
        return chaves;
    }
}
