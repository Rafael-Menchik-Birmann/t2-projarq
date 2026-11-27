package br.com.planosdevoo.aplicacao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record NovaAeroviaDTO(
        @Schema(example = "R9") @NotBlank String id,
        @Schema(example = "GRU") @NotBlank String origem,
        @Schema(example = "FLN") @NotBlank String destino,
        @Schema(example = "490") @NotNull @Positive Double distanciaKm) {
}
