package br.com.planosdevoo.registro.infra.adapters.in.rest;

import br.com.planosdevoo.registro.domain.model.RegistroDeAprovacao;
import br.com.planosdevoo.registro.domain.ports.in.usecases.ConsultarRegistrosUseCase;
import br.com.planosdevoo.registro.infra.adapters.in.rest.dto.RegistroResponse;
import br.com.planosdevoo.registro.infra.adapters.in.rest.dto.RegistroResumoResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/registros")
@Tag(name = "Registros de aprovação", description = "Histórico das aprovações recebidas pelo RabbitMQ (cópia dos dados).")
public class RegistroController {

    private final ConsultarRegistrosUseCase consultar;
    private final ObjectMapper json;

    public RegistroController(ConsultarRegistrosUseCase consultar, ObjectMapper json) {
        this.consultar = consultar;
        this.json = json;
    }

    @GetMapping
    @Operation(summary = "Lista os registros (um por plano aprovado), ordenados pelo plano")
    public List<RegistroResumoResponse> listar() {
        return consultar.listar().stream().map(RegistroResumoResponse::de).toList();
    }

    @GetMapping("/{planoId}")
    @Operation(summary = "Registro da aprovação de um plano, com a cópia integral da mensagem recebida")
    public RegistroResponse doPlano(@PathVariable Long planoId) throws JsonProcessingException {
        RegistroDeAprovacao r = consultar.doPlano(planoId);
        return new RegistroResponse(RegistroResumoResponse.de(r), json.readTree(r.conteudo()));
    }
}
