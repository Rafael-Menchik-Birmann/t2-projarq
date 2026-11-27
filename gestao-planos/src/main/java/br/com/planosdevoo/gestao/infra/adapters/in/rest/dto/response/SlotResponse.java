package br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response;

import java.time.LocalDateTime;

public record SlotResponse(LocalDateTime inicio, LocalDateTime fim) {
}
