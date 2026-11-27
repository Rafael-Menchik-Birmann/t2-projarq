package br.com.planosdevoo.gestao.domain.model.ocupacao;

import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.tempo.SlotHorario;

import java.util.Objects;

/** Reserva de uma altitude de uma aerovia durante um slot. */
public record ReservaAerovia(Long planoId, SlotHorario slot, String aeroviaId, Altitude altitude) implements Reserva {

    public ReservaAerovia {
        Objects.requireNonNull(planoId, "plano");
        Objects.requireNonNull(slot, "slot");
        Objects.requireNonNull(aeroviaId, "aerovia");
        Objects.requireNonNull(altitude, "altitude");
    }
}
