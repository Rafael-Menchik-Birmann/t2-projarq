package br.com.planosdevoo.api;

import br.com.planosdevoo.aplicacao.ServicoRede;
import br.com.planosdevoo.aplicacao.dto.AeroportoDTO;
import br.com.planosdevoo.aplicacao.dto.AeroviaDTO;
import br.com.planosdevoo.aplicacao.dto.NovaAeroviaDTO;
import br.com.planosdevoo.aplicacao.dto.NovoAeroportoDTO;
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
@Tag(name = "Rede aérea", description = "Aeroportos e aerovias (UC01–UC04). Aerovias não podem ser alteradas nem excluídas.")
public class RedeController {

    private final ServicoRede servico;

    public RedeController(ServicoRede servico) {
        this.servico = servico;
    }

    @GetMapping("/aeroportos")
    @Operation(summary = "Lista os aeroportos cadastrados")
    public List<AeroportoDTO> listarAeroportos() {
        return servico.listarAeroportos();
    }

    @GetMapping("/aeroportos/{codigo}")
    @Operation(summary = "Consulta um aeroporto pelo código")
    public AeroportoDTO buscarAeroporto(@PathVariable String codigo) {
        return servico.buscarAeroporto(codigo);
    }

    @PostMapping("/aeroportos")
    @Operation(summary = "Cadastra um novo aeroporto", description = "As vagas são criadas numeradas de 1 a quantidadeVagas.")
    public ResponseEntity<AeroportoDTO> cadastrarAeroporto(@Valid @RequestBody NovoAeroportoDTO dados) {
        AeroportoDTO criado = servico.cadastrarAeroporto(dados);
        return ResponseEntity.created(URI.create("/api/aeroportos/" + criado.codigo())).body(criado);
    }

    @GetMapping("/aerovias")
    @Operation(summary = "Lista as aerovias cadastradas")
    public List<AeroviaDTO> listarAerovias() {
        return servico.listarAerovias();
    }

    @GetMapping("/aerovias/{id}")
    @Operation(summary = "Consulta uma aerovia pelo identificador")
    public AeroviaDTO buscarAerovia(@PathVariable String id) {
        return servico.buscarAerovia(id);
    }

    @PostMapping("/aerovias")
    @Operation(summary = "Cadastra uma nova aerovia (ligação orientada origem → destino)",
            description = "O identificador deve ser novo: aerovias existentes não são alteradas nem substituídas.")
    public ResponseEntity<AeroviaDTO> cadastrarAerovia(@Valid @RequestBody NovaAeroviaDTO dados) {
        AeroviaDTO criada = servico.cadastrarAerovia(dados);
        return ResponseEntity.created(URI.create("/api/aerovias/" + criada.id())).body(criada);
    }
}
