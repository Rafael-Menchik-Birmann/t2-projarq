package br.com.planosdevoo.dominio.ocupacao;

import br.com.planosdevoo.dominio.planos.PlanoDeVoo;
import br.com.planosdevoo.dominio.tempo.SlotHorario;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Reserva de um recurso (altitude de aerovia ou vaga de aeroporto) por um slot de uma hora,
 * efetivada na aprovação de um plano. Uma linha por recurso e por slot: a exclusividade é
 * garantida por restrições de unicidade no banco — (aerovia, altitude, slot) e (vaga, slot).
 */
@Entity
@Table(name = "reserva")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plano_id", nullable = false)
    private PlanoDeVoo plano;

    @Column(name = "slot_inicio", nullable = false)
    private LocalDateTime slotInicio;

    protected Reserva() {
        // JPA
    }

    protected Reserva(PlanoDeVoo plano, SlotHorario slot) {
        this.plano = plano;
        this.slotInicio = slot.inicio();
    }

    public Long getId() {
        return id;
    }

    public PlanoDeVoo getPlano() {
        return plano;
    }

    public SlotHorario getSlot() {
        return new SlotHorario(slotInicio);
    }
}
