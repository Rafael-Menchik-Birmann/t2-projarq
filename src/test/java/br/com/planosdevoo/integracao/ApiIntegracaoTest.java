package br.com.planosdevoo.integracao;

import br.com.planosdevoo.dominio.ocupacao.ControleDeOcupacao;
import br.com.planosdevoo.dominio.ocupacao.RepositorioReservas;
import br.com.planosdevoo.dominio.ocupacao.Reserva;
import br.com.planosdevoo.dominio.ocupacao.ReservaAerovia;
import br.com.planosdevoo.dominio.ocupacao.ReservaVaga;
import br.com.planosdevoo.dominio.ocupacao.NecessidadesDeRecursos;
import br.com.planosdevoo.dominio.planos.PlanoDeVoo;
import br.com.planosdevoo.dominio.planos.RepositorioPlanos;
import br.com.planosdevoo.dominio.planos.SituacaoPlano;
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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de integração de ponta a ponta: PostgreSQL real (Testcontainers), migrações Flyway
 * com os dados iniciais e chamadas HTTP à API. Os testes seguem a ordem de uma demonstração
 * (mesmo roteiro de docs/roteiro-demonstracao.http) e compartilham o banco.
 * <p>
 * O "agora" da aplicação é fixado em 2026-12-01 12:00: antes da data de referência
 * (2027-01-15) e depois do voo executado do plano 8 (2026-09-10).
 * Requer Docker; sem Docker os testes são ignorados.
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(properties = "app.relogio.agora=2026-12-01T12:00:00")
@AutoConfigureMockMvc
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
    TransactionTemplate tx;
    @Autowired
    RepositorioPlanos planos;
    @Autowired
    RepositorioReservas reservas;
    @Autowired
    ControleDeOcupacao controle;

    // ================================================================== dados iniciais

    @Test
    @Order(1)
    void dadosIniciais_pelomenos60PorCentoDasAeroviasOcupadasNaDataDeReferencia() throws Exception {
        mvc.perform(get("/api/ocupacao").param("data", D))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeAerovias").value(8))
                .andExpect(jsonPath("$.aeroviasComOcupacao").value(7));
        mvc.perform(get("/api/aerovias")).andExpect(jsonPath("$.length()").value(8));
        mvc.perform(get("/api/aeroportos/GRU")).andExpect(jsonPath("$.quantidadeVagas").value(115));
        mvc.perform(get("/api/planos").param("situacao", "APROVADO")).andExpect(jsonPath("$.length()").value(8));
    }

    @Test
    @Order(2)
    void dadosIniciais_reservasSaoConsequenciaDosPlanosAprovados() {
        tx.executeWithoutResult(status -> {
            for (PlanoDeVoo plano : planos.porSituacao(SituacaoPlano.APROVADO)) {
                assertEquals(chaves(controle.necessidadesDe(plano)), chaves(reservas.reservasDoPlano(plano.getId())),
                        "reservas do plano " + plano.getId());
            }
            for (PlanoDeVoo plano : planos.porSituacao(SituacaoPlano.CANCELADO)) {
                assertTrue(reservas.reservasDoPlano(plano.getId()).isEmpty());
            }
        });
    }

    // ================================================================== ciclo completo

    @Test
    @Order(10)
    void cicloDoPlano_criarDefinirPercursoValidarAprovar() throws Exception {
        long id = criarPlano(1, "PR-GOA", "POA", "CWB", D + "T20:00:00");
        incluirTrecho(id, "R1", 30000, D + "T20:00:00", "{\"tipo\":\"SOBREVOO\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.percurso[0].chegadaPrevista").value(D + "T20:26:00"));
        incluirTrecho(id, "R4", 30000, D + "T20:26:00", pouso(7, 30))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.chegadaAoDestino").value(D + "T20:44:00"));

        mvc.perform(get("/api/planos/{id}/validacao", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valido").value(true));

        // validar NÃO reserva: a altitude continua livre
        assertTrue(altitudesLivres("R1", D + "T20:00:00", D + "T20:30:00").contains(30000));

        mvc.perform(post("/api/planos/{id}/aprovacao", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plano.situacao").value("APROVADO"))
                .andExpect(jsonPath("$.reservasEfetivadas").value(4));   // R1 20h, R4 20h, CWB#7 20h e 21h

        assertFalse(altitudesLivres("R1", D + "T20:00:00", D + "T20:30:00").contains(30000));

        // somente planos em edição podem ser modificados
        incluirTrecho(id, "R6", 30000, D + "T21:14:00", pouso(1, 30)).andExpect(status().isConflict());
    }

    // ================================================================== falhas de validação

    @Test
    @Order(20)
    void falhas_percursoInconsistenteEHorarioIncompativel() throws Exception {
        long id = criarPlano(2, "PR-AZU", "POA", "GRU", D + "T21:00:00");
        incluirTrecho(id, "R1", 30000, D + "T21:00:00", "{\"tipo\":\"SOBREVOO\"}");
        incluirTrecho(id, "R6", 30000, D + "T21:10:00", pouso(1, 30));   // R1 chega a FLN, R6 parte de CWB; e 21:10 ≠ 21:27
        String validacao = validar(id);
        assertTrue(validacao.contains("PERCURSO_DESCONTINUO"));
        assertTrue(validacao.contains("HORARIO_INCOMPATIVEL"));
        mvc.perform(post("/api/planos/{id}/aprovacao", id))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.validacao.valido").value(false));
        mvc.perform(get("/api/planos/{id}", id)).andExpect(jsonPath("$.situacao").value("EM_EDICAO"));
    }

    @Test
    @Order(21)
    void falhas_restricaoDaAeronaveEAutonomia() throws Exception {
        long particular = criarPlano(3, "PP-JET", "POA", "FLN", D + "T21:00:00");
        incluirTrecho(particular, "R1", 30000, D + "T21:00:00", pouso(3, 30));
        assertTrue(validar(particular).contains("OPERACAO_NAO_PERMITIDA"));

        long carga = criarPlano(3, "PR-LTM", "POA", "FLN", D + "T08:00:00");
        incluirTrecho(carga, "R1", 30000, D + "T08:00:00", pouso(3, 30));
        assertTrue(validar(carga).contains("OPERACAO_NAO_PERMITIDA"));

        long curto = criarPlano(4, "PT-LEV", "POA", "GRU", D + "T21:00:00");
        incluirTrecho(curto, "R2", 26000, D + "T21:00:00", pouso(3, 30));   // 865 km > 85% de 900 km
        assertTrue(validar(curto).contains("AUTONOMIA_INSUFICIENTE"));
    }

    @Test
    @Order(22)
    void falhas_conflitoNaAeroviaEVagaIndisponivel() throws Exception {
        long aerovia = criarPlano(5, "PR-AZU", "POA", "GRU", D + "T08:30:00");
        incluirTrecho(aerovia, "R2", 30000, D + "T08:30:00", pouso(50, 30));   // plano 1 usa R2/30000 08h–10h
        assertTrue(validar(aerovia).contains("ALTITUDE_INDISPONIVEL"));

        long vaga = criarPlano(5, "PR-AZU", "POA", "FLN", D + "T13:00:00");
        incluirTrecho(vaga, "R1", 31000, D + "T13:00:00", pouso(1, 30));       // plano 6 ocupa FLN#1 12h–15h
        String v = validar(vaga);
        assertTrue(v.contains("VAGA_INDISPONIVEL"));
        assertFalse(v.contains("ALTITUDE_INDISPONIVEL"));
    }

    // ================================================================== aprovação

    @Test
    @Order(30)
    void aprovacaoConsideraADisponibilidadeNoMomentoENaoDeixaReservasParciais() throws Exception {
        assertTrue(validar(11).contains("\"valido\":true"));
        assertTrue(validar(12).contains("\"valido\":true"));

        mvc.perform(post("/api/planos/11/aprovacao")).andExpect(status().isOk());

        // o 12 era válido, mas agora a altitude R5/31000 do slot 19h foi reservada pelo 11
        mvc.perform(post("/api/planos/12/aprovacao"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.validacao.violacoes[0].codigo").value("ALTITUDE_INDISPONIVEL"));
        mvc.perform(get("/api/planos/12")).andExpect(jsonPath("$.situacao").value("EM_EDICAO"));

        // nenhuma reserva parcial: a vaga 6 de FLN (que estava livre) continua livre
        mvc.perform(get("/api/ocupacao/aeroportos/FLN/vagas-disponiveis")
                        .param("inicio", D + "T19:58:00").param("fim", D + "T20:28:00"))
                .andExpect(jsonPath("$.vagasOcupadas.length()").value(1));   // só a vaga 5 (plano 11)
    }

    // ================================================================== cancelamento e abandono

    @Test
    @Order(40)
    void cancelamento_planoFuturoLiberaReservas_planoExecutadoNaoPodeSerCancelado() throws Exception {
        assertFalse(altitudesLivres("R2", D + "T08:00:00", D + "T10:00:00").contains(30000));
        mvc.perform(post("/api/planos/1/cancelamento"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plano.situacao").value("CANCELADO"))
                .andExpect(jsonPath("$.reservasLiberadas").value(4));
        assertTrue(altitudesLivres("R2", D + "T08:00:00", D + "T10:00:00").contains(30000));

        mvc.perform(get("/api/planos/8")).andExpect(jsonPath("$.executado").value(true));
        mvc.perform(post("/api/planos/8/cancelamento")).andExpect(status().isConflict());
        mvc.perform(post("/api/planos/12/cancelamento")).andExpect(status().isConflict());   // em edição
    }

    @Test
    @Order(41)
    void abandono_eConsultaPorSituacao() throws Exception {
        mvc.perform(post("/api/planos/12/abandono"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("ABANDONADO"));
        incluirTrecho(12, "R4", 31000, D + "T20:28:00", pouso(1, 30)).andExpect(status().isConflict());
        mvc.perform(get("/api/planos/12/validacao")).andExpect(status().isConflict());
        mvc.perform(post("/api/planos/12/aprovacao")).andExpect(status().isConflict());

        String abandonados = mvc.perform(get("/api/planos").param("situacao", "ABANDONADO")).andReturn().getResponse().getContentAsString();
        assertEquals(Set.of(10L, 12L), ids(abandonados));
        String cancelados = mvc.perform(get("/api/planos").param("situacao", "CANCELADO")).andReturn().getResponse().getContentAsString();
        assertEquals(Set.of(1L, 9L), ids(cancelados));
    }

    // ================================================================== rede, frota e erros

    @Test
    @Order(50)
    void redeEFrota_cadastrosEImutabilidadeDasAerovias() throws Exception {
        mvc.perform(post("/api/aerovias").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"R1\",\"origem\":\"POA\",\"destino\":\"GRU\",\"distanciaKm\":10}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/aeroportos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"SDU\",\"nome\":\"Santos Dumont\",\"quantidadeVagas\":20}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/aerovias").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"R9\",\"origem\":\"GRU\",\"destino\":\"SDU\",\"distanciaKm\":340}"))
                .andExpect(status().isCreated());
        mvc.perform(put("/api/aerovias/R9").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/api/aeronaves").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoria\":\"CARGA\",\"prefixo\":\"PR-NEW\",\"velocidadeCruzeiroKmh\":800,"
                                + "\"autonomiaKm\":5000,\"companhiaAerea\":\"Total\",\"capacidadeCargaToneladas\":20}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoria").value("CARGA"));
        mvc.perform(post("/api/pilotos").contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"Gabriela\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    @Order(51)
    void erros_404_400() throws Exception {
        mvc.perform(get("/api/planos/9999")).andExpect(status().isNotFound());
        mvc.perform(post("/api/planos").contentType(MediaType.APPLICATION_JSON).content("{\"pilotoId\":1}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/ocupacao/aerovias/R1/altitudes-disponiveis").param("inicio", "ontem").param("fim", "hoje"))
                .andExpect(status().isBadRequest());
    }

    // ================================================================== auxiliares

    private long criarPlano(long piloto, String aeronave, String origem, String destino, String partida) throws Exception {
        String corpo = """
                {"pilotoId": %d, "aeronave": "%s", "origem": "%s", "destino": "%s", "partidaPrevista": "%s"}
                """.formatted(piloto, aeronave, origem, destino, partida);
        String resposta = mvc.perform(post("/api/planos").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(resposta).get("id").asLong();
    }

    private ResultActions incluirTrecho(long plano, String aerovia, int altitude, String entrada, String aoChegar) throws Exception {
        String corpo = """
                {"aerovia": "%s", "altitudePes": %d, "entradaPrevista": "%s", "aoChegar": %s}
                """.formatted(aerovia, altitude, entrada, aoChegar);
        return mvc.perform(post("/api/planos/{id}/trechos", plano).contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    private static String pouso(int vaga, int permanencia) {
        return "{\"tipo\":\"POUSO\",\"vaga\":%d,\"permanenciaMin\":%d}".formatted(vaga, permanencia);
    }

    private String validar(long plano) throws Exception {
        return mvc.perform(get("/api/planos/{id}/validacao", plano))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private Set<Integer> altitudesLivres(String aerovia, String inicio, String fim) throws Exception {
        String resposta = mvc.perform(get("/api/ocupacao/aerovias/{a}/altitudes-disponiveis", aerovia)
                        .param("inicio", inicio).param("fim", fim))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Set<Integer> livres = new TreeSet<>();
        json.readTree(resposta).get("altitudesDisponiveis").forEach(n -> livres.add(n.asInt()));
        return livres;
    }

    private Set<Long> ids(String listaDePlanos) throws Exception {
        Set<Long> ids = new TreeSet<>();
        for (JsonNode plano : json.readTree(listaDePlanos)) {
            ids.add(plano.get("id").asLong());
        }
        return ids;
    }

    private static Set<String> chaves(NecessidadesDeRecursos n) {
        Set<String> chaves = new TreeSet<>();
        n.altitudes().forEach(u -> u.slots().forEach(s -> chaves.add("A|" + u.aerovia().getId() + "|" + u.altitude().pes() + "|" + s.inicio())));
        n.vagas().forEach(u -> u.slots().forEach(s -> chaves.add("V|" + u.vaga() + "|" + s.inicio())));
        return chaves;
    }

    private static Set<String> chaves(java.util.List<Reserva> lista) {
        Set<String> chaves = new TreeSet<>();
        for (Reserva r : lista) {
            if (r instanceof ReservaAerovia a) {
                chaves.add("A|" + a.getAerovia().getId() + "|" + a.getAltitude().pes() + "|" + r.getSlot().inicio());
            } else if (r instanceof ReservaVaga v) {
                chaves.add("V|" + v.getVaga() + "|" + r.getSlot().inicio());
            }
        }
        return chaves;
    }
}
