package br.com.planosdevoo.registro.infra.adapters.in.rest.dto;

import br.com.planosdevoo.registro.domain.model.RegistroDeAprovacao;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

public record RegistroResumoResponse(Long planoId, UUID eventoId, int versaoContrato, Instant aprovadoEm,
                                     Instant recebidoEm, String criador, String piloto, String aeronave,
                                     String origem, String destino, LocalDateTime partidaPrevista,
                                     LocalDateTime chegadaPrevista, int quantidadeTrechos) {

    public static RegistroResumoResponse de(RegistroDeAprovacao r) {
        return new RegistroResumoResponse(r.planoId(), r.eventoId(), r.versaoContrato(), r.aprovadoEm(), r.recebidoEm(),
                r.criador(), r.piloto(), r.aeronave(), r.origem(), r.destino(), r.partidaPrevista(),
                r.chegadaPrevista(), r.quantidadeTrechos());
    }
}
