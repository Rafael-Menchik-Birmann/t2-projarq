package br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.request;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Corpo do cadastro de aeronave; o campo {@code categoria} seleciona o tipo concreto. */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "categoria")
@JsonSubTypes({
        @JsonSubTypes.Type(value = NovaAeronaveRequest.Particular.class, name = "PARTICULAR"),
        @JsonSubTypes.Type(value = NovaAeronaveRequest.Passageiros.class, name = "PASSAGEIROS"),
        @JsonSubTypes.Type(value = NovaAeronaveRequest.Carga.class, name = "CARGA")
})
@Schema(description = "Use categoria = PARTICULAR, PASSAGEIROS ou CARGA",
        oneOf = {NovaAeronaveRequest.Particular.class, NovaAeronaveRequest.Passageiros.class, NovaAeronaveRequest.Carga.class})
public sealed interface NovaAeronaveRequest {

    @Schema(name = "NovaAeronaveParticular")
    record Particular(@Schema(example = "PT-NEW") @NotBlank String prefixo,
                      @Schema(example = "720") @NotNull @Positive Double velocidadeCruzeiroKmh,
                      @Schema(example = "2500") @NotNull @Positive Double autonomiaKm,
                      @Schema(example = "Líder Aviação") @NotBlank String empresaManutencao) implements NovaAeronaveRequest {
    }

    @Schema(name = "NovaAeronavePassageiros")
    record Passageiros(@Schema(example = "PR-XMS") @NotBlank String prefixo,
                       @Schema(example = "830") @NotNull @Positive Double velocidadeCruzeiroKmh,
                       @Schema(example = "5000") @NotNull @Positive Double autonomiaKm,
                       @Schema(example = "LATAM") @NotBlank String companhiaAerea,
                       @Schema(example = "174") @NotNull @Positive Integer capacidadePassageiros) implements NovaAeronaveRequest {
    }

    @Schema(name = "NovaAeronaveCarga")
    record Carga(@Schema(example = "PR-CRG") @NotBlank String prefixo,
                 @Schema(example = "800") @NotNull @Positive Double velocidadeCruzeiroKmh,
                 @Schema(example = "5500") @NotNull @Positive Double autonomiaKm,
                 @Schema(example = "Total Linhas Aéreas") @NotBlank String companhiaAerea,
                 @Schema(example = "23.5") @NotNull @Positive Double capacidadeCargaToneladas) implements NovaAeronaveRequest {
    }
}
