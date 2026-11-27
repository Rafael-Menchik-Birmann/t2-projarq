package br.com.planosdevoo.api;

import br.com.planosdevoo.aplicacao.ServicoFrota;
import br.com.planosdevoo.aplicacao.dto.AeronaveDTO;
import br.com.planosdevoo.aplicacao.dto.NovaAeronaveDTO;
import br.com.planosdevoo.aplicacao.dto.NovoPilotoDTO;
import br.com.planosdevoo.aplicacao.dto.PilotoDTO;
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

@RestController
@RequestMapping("/api")
@Tag(name = "Frota e pilotos", description = "Consulta e cadastro de pilotos e aeronaves (UC05, UC06).")
public class FrotaController {

    private final ServicoFrota servico;

    public FrotaController(ServicoFrota servico) {
        this.servico = servico;
    }

    @GetMapping("/pilotos")
    @Operation(summary = "Lista os pilotos")
    public List<PilotoDTO> listarPilotos() {
        return servico.listarPilotos();
    }

    @GetMapping("/pilotos/{id}")
    @Operation(summary = "Consulta um piloto")
    public PilotoDTO buscarPiloto(@PathVariable Long id) {
        return servico.buscarPiloto(id);
    }

    @PostMapping("/pilotos")
    @Operation(summary = "Cadastra um piloto")
    public ResponseEntity<PilotoDTO> cadastrarPiloto(@Valid @RequestBody NovoPilotoDTO dados) {
        PilotoDTO criado = servico.cadastrarPiloto(dados);
        return ResponseEntity.created(URI.create("/api/pilotos/" + criado.id())).body(criado);
    }

    @GetMapping("/aeronaves")
    @Operation(summary = "Lista as aeronaves, com as regras de operação de cada categoria")
    public List<AeronaveDTO> listarAeronaves() {
        return servico.listarAeronaves();
    }

    @GetMapping("/aeronaves/{prefixo}")
    @Operation(summary = "Consulta uma aeronave pelo prefixo")
    public AeronaveDTO buscarAeronave(@PathVariable String prefixo) {
        return servico.buscarAeronave(prefixo);
    }

    @PostMapping("/aeronaves")
    @Operation(summary = "Cadastra uma aeronave",
            description = "O campo `categoria` (PARTICULAR, PASSAGEIROS ou CARGA) define os demais campos exigidos.")
    public ResponseEntity<AeronaveDTO> cadastrarAeronave(@Valid @RequestBody NovaAeronaveDTO dados) {
        AeronaveDTO criada = servico.cadastrarAeronave(dados);
        return ResponseEntity.created(URI.create("/api/aeronaves/" + criada.prefixo())).body(criada);
    }
}
