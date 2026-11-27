package br.com.planosdevoo.rede.infra.adapters.in.rest;

import br.com.planosdevoo.rede.domain.ports.in.usecases.CadastrarAeroviaCommand;
import br.com.planosdevoo.rede.domain.ports.in.usecases.CadastrarAeroviaUseCase;
import br.com.planosdevoo.rede.domain.ports.in.usecases.ConsultarAeroviasUseCase;
import br.com.planosdevoo.rede.infra.adapters.in.rest.dto.AeroviaResponse;
import br.com.planosdevoo.rede.infra.adapters.in.rest.dto.NovaAeroviaRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/aerovias")
@Tag(name = "Aerovias", description = "Cadastro e consulta de aerovias (UC03/04). Aerovias são imutáveis: não há PUT nem DELETE.")
public class AeroviaController {

    private final ConsultarAeroviasUseCase consultar;
    private final CadastrarAeroviaUseCase cadastrar;

    public AeroviaController(ConsultarAeroviasUseCase consultar, CadastrarAeroviaUseCase cadastrar) {
        this.consultar = consultar;
        this.cadastrar = cadastrar;
    }

    @GetMapping
    @Operation(summary = "Lista aerovias, opcionalmente filtrando por origem e/ou destino")
    public List<AeroviaResponse> listar(@RequestParam(required = false) String origem,
                                        @RequestParam(required = false) String destino) {
        return consultar.listarAerovias(origem, destino).stream().map(AeroviaResponse::de).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta uma aerovia pelo identificador")
    public AeroviaResponse buscar(@PathVariable String id) {
        return AeroviaResponse.de(consultar.buscarAerovia(id));
    }

    @PostMapping
    @Operation(summary = "Cadastra uma aerovia orientada; origem e destino devem existir; id repetido → 409")
    public ResponseEntity<AeroviaResponse> cadastrar(@Valid @RequestBody NovaAeroviaRequest dados) {
        AeroviaResponse criada = AeroviaResponse.de(cadastrar.cadastrar(
                new CadastrarAeroviaCommand(dados.id(), dados.origem(), dados.destino(), dados.distanciaKm())));
        return ResponseEntity.created(URI.create("/api/aerovias/" + criada.id())).body(criada);
    }
}
