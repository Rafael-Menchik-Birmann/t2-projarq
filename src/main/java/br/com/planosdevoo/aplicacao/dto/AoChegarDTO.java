package br.com.planosdevoo.aplicacao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * SOBREVOO: sem vaga e sem permanência. POUSO: vaga pretendida (número da vaga no aeroporto
 * de destino da aerovia) e permanência em minutos — obrigatórios, inclusive no destino final.
 */
public record AoChegarDTO(
        @Schema(example = "POUSO") @NotNull TipoPassagem tipo,
        @Schema(example = "7", description = "Obrigatório quando tipo = POUSO") Integer vaga,
        @Schema(example = "30", description = "Obrigatório quando tipo = POUSO") Integer permanenciaMin) {
}
