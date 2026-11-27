package br.com.planosdevoo.aplicacao.dto;

import java.util.List;

/** Recursos (altitudes por aerovia e vagas por aeroporto) e os slots correspondentes. */
public record RecursosDTO(List<UsoAltitudeDTO> altitudes, List<UsoVagaDTO> vagas) {

    public record UsoAltitudeDTO(int trecho, String aerovia, int altitudePes, List<SlotDTO> slots) {
    }

    public record UsoVagaDTO(int trecho, String aeroporto, int vaga, List<SlotDTO> slots) {
    }
}
