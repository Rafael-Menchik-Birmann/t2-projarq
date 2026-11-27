package br.com.planosdevoo.gestao.domain.model.ocupacao;

import br.com.planosdevoo.gestao.domain.model.rede.VagaRef;
import br.com.planosdevoo.gestao.domain.model.tempo.SlotHorario;

import java.util.Objects;

/** Reserva de uma vaga de aeroporto durante um slot. */
public record ReservaVaga(Long planoId, SlotHorario slot, VagaRef vaga) implements Reserva {

    public ReservaVaga {
        Objects.requireNonNull(planoId, "plano");
        Objects.requireNonNull(slot, "slot");
        Objects.requireNonNull(vaga, "vaga");
    }
}
