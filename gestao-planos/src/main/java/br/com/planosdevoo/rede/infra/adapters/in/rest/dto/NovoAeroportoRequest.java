package br.com.planosdevoo.rede.infra.adapters.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record NovoAeroportoRequest(
        @Schema(example = "SDU") @NotBlank String codigo,
        @Schema(example = "Aeroporto Santos Dumont — Rio de Janeiro") @NotBlank String nome,
        @Schema(example = "20") @NotNull @Positive Integer quantidadeVagas) {
}
