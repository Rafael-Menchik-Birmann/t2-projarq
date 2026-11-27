package br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record NovoPilotoRequest(@Schema(example = "Gabriela Nunes") @NotBlank String nome) {
}
