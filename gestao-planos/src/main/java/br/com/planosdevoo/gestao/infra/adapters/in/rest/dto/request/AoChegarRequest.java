package br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.request;

import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.TipoPassagem;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record AoChegarRequest(
        @Schema(example = "POUSO") @NotNull TipoPassagem tipo,
        @Schema(example = "7", description = "Obrigatório quando tipo = POUSO") Integer vaga,
        @Schema(example = "30", description = "Obrigatório quando tipo = POUSO") Integer permanenciaMin) {
}
