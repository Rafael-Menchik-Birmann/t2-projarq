package br.com.planosdevoo.aplicacao.dto;

import br.com.planosdevoo.dominio.frota.Aeronave;
import br.com.planosdevoo.dominio.frota.AeronaveCarga;
import br.com.planosdevoo.dominio.frota.AeronaveParticular;
import br.com.planosdevoo.dominio.frota.AeronavePassageiros;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Dados para cadastro de aeronave. O campo {@code categoria} seleciona o tipo concreto.
 * Nova categoria de aeronave = nova subclasse de {@link Aeronave} + novo record aqui.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "categoria")
@JsonSubTypes({
        @JsonSubTypes.Type(value = NovaAeronaveDTO.Particular.class, name = AeronaveParticular.CATEGORIA),
        @JsonSubTypes.Type(value = NovaAeronaveDTO.Passageiros.class, name = AeronavePassageiros.CATEGORIA),
        @JsonSubTypes.Type(value = NovaAeronaveDTO.Carga.class, name = AeronaveCarga.CATEGORIA)
})
@Schema(description = "Use categoria = PARTICULAR, PASSAGEIROS ou CARGA",
        oneOf = {NovaAeronaveDTO.Particular.class, NovaAeronaveDTO.Passageiros.class, NovaAeronaveDTO.Carga.class})
public sealed interface NovaAeronaveDTO {

    Aeronave criar();

    @Schema(name = "NovaAeronaveParticular")
    record Particular(@Schema(example = "PT-NEW") @NotBlank String prefixo,
                      @Schema(example = "720") @NotNull @Positive Double velocidadeCruzeiroKmh,
                      @Schema(example = "2500") @NotNull @Positive Double autonomiaKm,
                      @Schema(example = "Líder Aviação") @NotBlank String empresaManutencao) implements NovaAeronaveDTO {
        @Override
        public Aeronave criar() {
            return new AeronaveParticular(prefixo, velocidadeCruzeiroKmh, autonomiaKm, empresaManutencao);
        }
    }

    @Schema(name = "NovaAeronavePassageiros")
    record Passageiros(@Schema(example = "PR-NEW") @NotBlank String prefixo,
                       @Schema(example = "830") @NotNull @Positive Double velocidadeCruzeiroKmh,
                       @Schema(example = "5000") @NotNull @Positive Double autonomiaKm,
                       @Schema(example = "LATAM") @NotBlank String companhiaAerea,
                       @Schema(example = "174") @NotNull @Positive Integer capacidadePassageiros) implements NovaAeronaveDTO {
        @Override
        public Aeronave criar() {
            return new AeronavePassageiros(prefixo, velocidadeCruzeiroKmh, autonomiaKm, companhiaAerea, capacidadePassageiros);
        }
    }

    @Schema(name = "NovaAeronaveCarga")
    record Carga(@Schema(example = "PR-CRG") @NotBlank String prefixo,
                 @Schema(example = "800") @NotNull @Positive Double velocidadeCruzeiroKmh,
                 @Schema(example = "5500") @NotNull @Positive Double autonomiaKm,
                 @Schema(example = "Total Linhas Aéreas") @NotBlank String companhiaAerea,
                 @Schema(example = "23.5") @NotNull @Positive Double capacidadeCargaToneladas) implements NovaAeronaveDTO {
        @Override
        public Aeronave criar() {
            return new AeronaveCarga(prefixo, velocidadeCruzeiroKmh, autonomiaKm, companhiaAerea, capacidadeCargaToneladas);
        }
    }
}
