package br.com.planosdevoo.dominio.ocupacao;

import br.com.planosdevoo.dominio.planos.PlanoDeVoo;
import br.com.planosdevoo.dominio.rede.Vaga;
import br.com.planosdevoo.dominio.tempo.SlotHorario;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/** Reserva de uma vaga de estacionamento durante um slot. */
@Entity
@DiscriminatorValue("VAGA")
public class ReservaVaga extends Reserva {

    @ManyToOne
    @JoinColumn(name = "vaga_id")
    private Vaga vaga;

    protected ReservaVaga() {
        // JPA
    }

    public ReservaVaga(PlanoDeVoo plano, SlotHorario slot, Vaga vaga) {
        super(plano, slot);
        this.vaga = vaga;
    }

    public Vaga getVaga() {
        return vaga;
    }
}
