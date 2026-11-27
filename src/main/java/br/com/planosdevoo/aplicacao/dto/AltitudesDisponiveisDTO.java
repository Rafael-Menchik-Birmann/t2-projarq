package br.com.planosdevoo.aplicacao.dto;

import java.time.LocalDateTime;
import java.util.List;

public record AltitudesDisponiveisDTO(
        String aerovia,
        String origem,
        String destino,
        LocalDateTime inicio,
        LocalDateTime fim,
        List<SlotDTO> slotsConsultados,
        List<Integer> altitudesDisponiveis,
        List<Integer> altitudesOcupadas) {
}
