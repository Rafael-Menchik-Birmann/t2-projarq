package br.com.planosdevoo.gestao.infra.adapters.in.rest;

import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.ConsultarDisponibilidadeUseCase;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.AltitudesDisponiveisResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.OcupacaoDoDiaResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.VagasDisponiveisResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.mapper.ResponseMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/ocupacao")
@Tag(name = "Ocupação", description = "Disponibilidade de altitudes e vagas (UC15, UC16). Situação no momento; nada é reservado.")
public class OcupacaoController {

    private final ConsultarDisponibilidadeUseCase consultar;

    public OcupacaoController(ConsultarDisponibilidadeUseCase consultar) {
        this.consultar = consultar;
    }

    @GetMapping("/aerovias/{aerovia}/altitudes-disponiveis")
    @Operation(summary = "Altitudes livres em TODOS os slots de 1 h tocados pelo período [inicio, fim)")
    public AltitudesDisponiveisResponse altitudes(
            @PathVariable String aerovia,
            @Parameter(example = "2027-01-15T08:00:00") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @Parameter(example = "2027-01-15T10:00:00") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseMapper.altitudes(consultar.altitudes(aerovia.trim().toUpperCase(), inicio, fim));
    }

    @GetMapping("/aeroportos/{aeroporto}/vagas-disponiveis")
    @Operation(summary = "Vagas cadastradas livres em TODOS os slots de 1 h tocados pelo período [inicio, fim)")
    public VagasDisponiveisResponse vagas(
            @PathVariable String aeroporto,
            @Parameter(example = "2027-01-15T12:00:00") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @Parameter(example = "2027-01-15T14:00:00") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseMapper.vagas(consultar.vagas(aeroporto.trim().toUpperCase(), inicio, fim));
    }

    @GetMapping
    @Operation(summary = "Panorama das reservas de um dia, por aerovia e por aeroporto")
    public OcupacaoDoDiaResponse ocupacaoDoDia(
            @Parameter(example = "2027-01-15") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return ResponseMapper.ocupacao(consultar.ocupacaoDoDia(data));
    }
}
