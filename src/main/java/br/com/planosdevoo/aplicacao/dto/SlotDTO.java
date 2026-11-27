package br.com.planosdevoo.aplicacao.dto;

import java.time.LocalDateTime;

/** Slot de uma hora [inicio, fim). */
public record SlotDTO(LocalDateTime inicio, LocalDateTime fim) {
}
