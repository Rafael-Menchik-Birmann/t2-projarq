package br.com.planosdevoo.gestao.infra.adapters.in.rest;

import br.com.planosdevoo.gestao.domain.ports.in.usecases.frota.CadastrarAeronaveUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.frota.CadastrarPilotoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.frota.ConsultarAeronavesUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.frota.ConsultarPilotosUseCase;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.request.NovaAeronaveRequest;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.request.NovoPilotoRequest;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.AeronaveResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.PilotoResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.mapper.RequestMapper;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.mapper.ResponseMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/** Adaptador de entrada REST de frota: converte DTO → Command e chama somente as portas *UseCase. */
@RestController
@RequestMapping("/api")
@Tag(name = "Frota e pilotos", description = "Consulta e cadastro de pilotos e aeronaves (UC05, UC06).")
public class FrotaController {

    private final ConsultarPilotosUseCase consultarPilotos;
    private final CadastrarPilotoUseCase cadastrarPiloto;
    private final ConsultarAeronavesUseCase consultarAeronaves;
    private final CadastrarAeronaveUseCase cadastrarAeronave;

    public FrotaController(ConsultarPilotosUseCase consultarPilotos, CadastrarPilotoUseCase cadastrarPiloto,
                           ConsultarAeronavesUseCase consultarAeronaves, CadastrarAeronaveUseCase cadastrarAeronave) {
        this.consultarPilotos = consultarPilotos;
        this.cadastrarPiloto = cadastrarPiloto;
        this.consultarAeronaves = consultarAeronaves;
        this.cadastrarAeronave = cadastrarAeronave;
    }

    @GetMapping("/pilotos")
    @Operation(summary = "Lista os pilotos")
    public List<PilotoResponse> listarPilotos() {
        return consultarPilotos.listarPilotos().stream().map(ResponseMapper::piloto).toList();
    }

    @GetMapping("/pilotos/{id}")
    @Operation(summary = "Consulta um piloto")
    public PilotoResponse buscarPiloto(@PathVariable Long id) {
        return ResponseMapper.piloto(consultarPilotos.buscarPiloto(id));
    }

    @PostMapping("/pilotos")
    @Operation(summary = "Cadastra um piloto")
    public ResponseEntity<PilotoResponse> cadastrarPiloto(@Valid @RequestBody NovoPilotoRequest dados) {
        PilotoResponse criado = ResponseMapper.piloto(cadastrarPiloto.cadastrar(RequestMapper.comando(dados)));
        return ResponseEntity.created(URI.create("/api/pilotos/" + criado.id())).body(criado);
    }

    @GetMapping("/aeronaves")
    @Operation(summary = "Lista as aeronaves, com as regras de operação de cada categoria")
    public List<AeronaveResponse> listarAeronaves() {
        return consultarAeronaves.listarAeronaves().stream().map(ResponseMapper::aeronave).toList();
    }

    @GetMapping("/aeronaves/{prefixo}")
    @Operation(summary = "Consulta uma aeronave pelo prefixo")
    public AeronaveResponse buscarAeronave(@PathVariable String prefixo) {
        return ResponseMapper.aeronave(consultarAeronaves.buscarAeronave(prefixo));
    }

    @PostMapping("/aeronaves")
    @Operation(summary = "Cadastra uma aeronave (campo categoria: PARTICULAR, PASSAGEIROS ou CARGA)")
    public ResponseEntity<AeronaveResponse> cadastrarAeronave(@Valid @RequestBody NovaAeronaveRequest dados) {
        AeronaveResponse criada = ResponseMapper.aeronave(cadastrarAeronave.cadastrar(RequestMapper.comando(dados)));
        return ResponseEntity.created(URI.create("/api/aeronaves/" + criada.prefixo())).body(criada);
    }
}
