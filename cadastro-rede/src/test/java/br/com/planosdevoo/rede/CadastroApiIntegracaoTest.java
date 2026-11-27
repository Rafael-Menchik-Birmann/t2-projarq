package br.com.planosdevoo.rede;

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
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Contrato HTTP do cadastro com PostgreSQL real (Testcontainers). Requer Docker. */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CadastroApiIntegracaoTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    MockMvc mvc;

    @Test
    @Order(1)
    void cargaInicialComAMalhaDaParte1() throws Exception {
        mvc.perform(get("/api/aeroportos")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(4));
        mvc.perform(get("/api/aerovias")).andExpect(jsonPath("$.length()").value(8));
        mvc.perform(get("/api/aeroportos/GRU/vagas")).andExpect(jsonPath("$.length()").value(115))
                .andExpect(jsonPath("$[0].identificador").value("GRU-01"));
        mvc.perform(get("/api/aerovias/R4")).andExpect(jsonPath("$.distanciaKm").value(245.0));
    }

    @Test
    @Order(2)
    void filtrosPorOrigemEDestino() throws Exception {
        mvc.perform(get("/api/aerovias").param("origem", "POA")).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/aerovias").param("destino", "CWB")).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/aerovias").param("origem", "FLN").param("destino", "POA"))
                .andExpect(jsonPath("$[0].id").value("R8"));
    }

    @Test
    @Order(3)
    void cadastrosEErros() throws Exception {
        mvc.perform(get("/api/aeroportos/XYZ")).andExpect(status().isNotFound());
        mvc.perform(post("/api/aerovias").contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"R9\",\"origem\":\"GRU\",\"destino\":\"SDU\",\"distanciaKm\":340}")).andExpect(status().isNotFound());
        mvc.perform(post("/api/aeroportos").contentType(MediaType.APPLICATION_JSON)
                .content("{\"codigo\":\"SDU\",\"nome\":\"Santos Dumont\",\"quantidadeVagas\":20}")).andExpect(status().isCreated());
        mvc.perform(post("/api/aeroportos").contentType(MediaType.APPLICATION_JSON)
                .content("{\"codigo\":\"SDU\",\"nome\":\"Outro\",\"quantidadeVagas\":1}")).andExpect(status().isConflict());
        mvc.perform(post("/api/aerovias").contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"R9\",\"origem\":\"GRU\",\"destino\":\"SDU\",\"distanciaKm\":340}")).andExpect(status().isCreated());
        mvc.perform(post("/api/aerovias").contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"R9\",\"origem\":\"GRU\",\"destino\":\"POA\",\"distanciaKm\":1}")).andExpect(status().isConflict());
        mvc.perform(put("/api/aerovias/R9").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/api/aeroportos").contentType(MediaType.APPLICATION_JSON).content("{\"codigo\":\"X\"}"))
                .andExpect(status().isBadRequest());
    }
}
