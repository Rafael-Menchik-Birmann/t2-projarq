package br.com.planosdevoo.api;

import br.com.planosdevoo.aplicacao.ServicoOcupacao;
import br.com.planosdevoo.aplicacao.dto.AltitudesDisponiveisDTO;
import br.com.planosdevoo.aplicacao.dto.OcupacaoDoDiaDTO;
import br.com.planosdevoo.aplicacao.dto.VagasDisponiveisDTO;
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
@Tag(name = "Ocupação", description = "Disponibilidade de altitudes e vagas (UC15, UC16). Representa a situação no momento; nada é reservado.")
public class OcupacaoController {

    private final ServicoOcupacao servico;

    public OcupacaoController(ServicoOcupacao servico) {
        this.servico = servico;
    }

    @GetMapping("/aerovias/{aerovia}/altitudes-disponiveis")
    @Operation(summary = "Altitudes livres em TODOS os slots de 1 h tocados pelo período [inicio, fim)")
    public AltitudesDisponiveisDTO altitudesDisponiveis(
            @PathVariable String aerovia,
            @Parameter(example = "2027-01-15T08:00:00") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @Parameter(example = "2027-01-15T10:00:00") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return servico.altitudesDisponiveis(aerovia, inicio, fim);
    }

    @GetMapping("/aeroportos/{aeroporto}/vagas-disponiveis")
    @Operation(summary = "Vagas livres em TODOS os slots de 1 h tocados pelo período [inicio, fim)")
    public VagasDisponiveisDTO vagasDisponiveis(
            @PathVariable String aeroporto,
            @Parameter(example = "2027-01-15T12:00:00") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @Parameter(example = "2027-01-15T14:00:00") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return servico.vagasDisponiveis(aeroporto, inicio, fim);
    }

    @GetMapping
    @Operation(summary = "Panorama das reservas de um dia, por aerovia e por aeroporto",
            description = "Útil para conferir a ocupação da data de referência (≥ 60% das aerovias com ocupação).")
    public OcupacaoDoDiaDTO ocupacaoDoDia(
            @Parameter(example = "2027-01-15") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return servico.ocupacaoDoDia(data);
    }
}
