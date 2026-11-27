package br.com.planosdevoo.aplicacao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/** Dados gerais do plano (criação e alteração). */
public record DadosDoPlanoDTO(
        @Schema(example = "1") @NotNull Long pilotoId,
        @Schema(example = "PR-GOA") @NotBlank String aeronave,
        @Schema(example = "POA") @NotBlank String origem,
        @Schema(example = "CWB") @NotBlank String destino,
        @Schema(example = "2027-01-15T20:00:00") @NotNull LocalDateTime partidaPrevista) {
}
