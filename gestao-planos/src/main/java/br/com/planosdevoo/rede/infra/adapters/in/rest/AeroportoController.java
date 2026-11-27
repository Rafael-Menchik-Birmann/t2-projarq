package br.com.planosdevoo.rede.infra.adapters.in.rest;

import br.com.planosdevoo.rede.domain.ports.in.usecases.CadastrarAeroportoCommand;
import br.com.planosdevoo.rede.domain.ports.in.usecases.CadastrarAeroportoUseCase;
import br.com.planosdevoo.rede.domain.ports.in.usecases.ConsultarAeroportosUseCase;
import br.com.planosdevoo.rede.infra.adapters.in.rest.dto.AeroportoResponse;
import br.com.planosdevoo.rede.infra.adapters.in.rest.dto.NovoAeroportoRequest;
import br.com.planosdevoo.rede.infra.adapters.in.rest.dto.VagaResponse;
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

/** Adaptador de entrada REST do cadastro de aeroportos. Depende apenas das portas de entrada. */
@RestController
@RequestMapping("/api/aeroportos")
@Tag(name = "Aeroportos", description = "Cadastro e consulta de aeroportos e vagas cadastradas (UC01/02).")
public class AeroportoController {

    private final ConsultarAeroportosUseCase consultar;
    private final CadastrarAeroportoUseCase cadastrar;

    public AeroportoController(ConsultarAeroportosUseCase consultar, CadastrarAeroportoUseCase cadastrar) {
        this.consultar = consultar;
        this.cadastrar = cadastrar;
    }

    @GetMapping
    @Operation(summary = "Lista os aeroportos cadastrados")
    public List<AeroportoResponse> listar() {
        return consultar.listarAeroportos().stream().map(AeroportoResponse::de).toList();
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Consulta um aeroporto pelo código")
    public AeroportoResponse buscar(@PathVariable String codigo) {
        return AeroportoResponse.de(consultar.buscarAeroporto(codigo));
    }

    @GetMapping("/{codigo}/vagas")
    @Operation(summary = "Lista as vagas cadastradas do aeroporto (existência; a ocupação é da gestão de planos)")
    public List<VagaResponse> vagas(@PathVariable String codigo) {
        String cod = codigo.trim().toUpperCase();
        return consultar.vagasDoAeroporto(cod).stream().map(n -> VagaResponse.de(cod, n)).toList();
    }

    @PostMapping
    @Operation(summary = "Cadastra um aeroporto (vagas numeradas de 1 a quantidadeVagas)")
    public ResponseEntity<AeroportoResponse> cadastrar(@Valid @RequestBody NovoAeroportoRequest dados) {
        AeroportoResponse criado = AeroportoResponse.de(cadastrar.cadastrar(
                new CadastrarAeroportoCommand(dados.codigo(), dados.nome(), dados.quantidadeVagas())));
        return ResponseEntity.created(URI.create("/api/aeroportos/" + criado.codigo())).body(criado);
    }
}
