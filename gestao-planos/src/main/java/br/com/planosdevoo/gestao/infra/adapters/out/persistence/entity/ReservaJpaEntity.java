package br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Reserva persistida: uma linha por recurso e por slot. A exclusividade é garantida pelos índices
 * únicos (aerovia, altitude, slot) e (vaga_aeroporto, vaga_numero, slot) do banco da gestão.
 */
@Entity
@Table(name = "reserva")
public class ReservaJpaEntity {

    public static final String AEROVIA = "AEROVIA";
    public static final String VAGA = "VAGA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo;

    @Column(name = "plano_id", nullable = false)
    private Long planoId;

    @Column(name = "slot_inicio", nullable = false)
    private LocalDateTime slotInicio;

    @Column(name = "aerovia_id", length = 20)
    private String aeroviaId;

    @Column(name = "altitude_pes")
    private Integer altitudePes;

    @Column(name = "vaga_aeroporto", length = 10)
    private String vagaAeroporto;

    @Column(name = "vaga_numero")
    private Integer vagaNumero;

    protected ReservaJpaEntity() {
    }

    public static ReservaJpaEntity deAerovia(Long planoId, LocalDateTime slot, String aeroviaId, int altitudePes) {
        ReservaJpaEntity r = new ReservaJpaEntity();
        r.tipo = AEROVIA;
        r.planoId = planoId;
        r.slotInicio = slot;
        r.aeroviaId = aeroviaId;
        r.altitudePes = altitudePes;
        return r;
    }

    public static ReservaJpaEntity deVaga(Long planoId, LocalDateTime slot, String aeroporto, int numero) {
        ReservaJpaEntity r = new ReservaJpaEntity();
        r.tipo = VAGA;
        r.planoId = planoId;
        r.slotInicio = slot;
        r.vagaAeroporto = aeroporto;
        r.vagaNumero = numero;
        return r;
    }

    public String getTipo() {
        return tipo;
    }

    public Long getPlanoId() {
        return planoId;
    }

    public LocalDateTime getSlotInicio() {
        return slotInicio;
    }

    public String getAeroviaId() {
        return aeroviaId;
    }

    public Integer getAltitudePes() {
        return altitudePes;
    }

    public String getVagaAeroporto() {
        return vagaAeroporto;
    }

    public Integer getVagaNumero() {
        return vagaNumero;
    }
}
