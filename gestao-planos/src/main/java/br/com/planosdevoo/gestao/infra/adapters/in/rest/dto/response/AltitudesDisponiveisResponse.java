package br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record AltitudesDisponiveisResponse(String aerovia, String origem, String destino, LocalDateTime inicio,
                                           LocalDateTime fim, List<SlotResponse> slotsConsultados,
                                           List<Integer> altitudesDisponiveis, List<Integer> altitudesOcupadas) {
}
