package br.com.planosdevoo.aplicacao.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Panorama das reservas de um dia (consequência dos planos aprovados). */
public record OcupacaoDoDiaDTO(
        LocalDate data,
        int totalDeAerovias,
        int aeroviasComOcupacao,
        List<AeroviaOcupadaDTO> aerovias,
        List<AeroportoOcupadoDTO> aeroportos) {

    public record AeroviaOcupadaDTO(String aerovia, String origem, String destino, List<ItemAltitude> reservas) {
    }

    public record ItemAltitude(LocalDateTime slot, int altitudePes, Long plano) {
    }

    public record AeroportoOcupadoDTO(String aeroporto, List<ItemVaga> reservas) {
    }

    public record ItemVaga(LocalDateTime slot, int vaga, Long plano) {
    }
}
