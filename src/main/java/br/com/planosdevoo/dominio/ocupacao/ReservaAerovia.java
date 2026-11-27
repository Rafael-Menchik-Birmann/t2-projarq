package br.com.planosdevoo.dominio.ocupacao;

import br.com.planosdevoo.dominio.planos.PlanoDeVoo;
import br.com.planosdevoo.dominio.rede.Aerovia;
import br.com.planosdevoo.dominio.rede.Altitude;
import br.com.planosdevoo.dominio.tempo.SlotHorario;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/** Reserva de uma altitude de uma aerovia durante um slot. */
@Entity
@DiscriminatorValue("AEROVIA")
public class ReservaAerovia extends Reserva {

    @ManyToOne
    @JoinColumn(name = "aerovia_id")
    private Aerovia aerovia;

    @Column(name = "altitude_pes")
    private Integer altitudePes;

    protected ReservaAerovia() {
        // JPA
    }

    public ReservaAerovia(PlanoDeVoo plano, SlotHorario slot, Aerovia aerovia, Altitude altitude) {
        super(plano, slot);
        this.aerovia = aerovia;
        this.altitudePes = altitude.pes();
    }

    public Aerovia getAerovia() {
        return aerovia;
    }

    public Altitude getAltitude() {
        return Altitude.de(altitudePes);
    }
}
