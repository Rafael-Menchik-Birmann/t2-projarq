package br.com.planosdevoo.aplicacao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/** Dados informados pelo usuário para um trecho. A chegada é calculada pelo sistema. */
public record DadosDoTrechoDTO(
        @Schema(example = "R1") @NotBlank String aerovia,
        @Schema(example = "30000") @NotNull Integer altitudePes,
        @Schema(example = "2027-01-15T20:00:00") @NotNull LocalDateTime entradaPrevista,
        @NotNull @Valid AoChegarDTO aoChegar) {
}
