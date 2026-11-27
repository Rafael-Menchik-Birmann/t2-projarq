package br.com.planosdevoo.rede.infra.adapters.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/** Aerovia persistida. {@code @Immutable}: o Hibernate nunca gera UPDATE (e o banco tem um gatilho que impede). */
@Entity
@Immutable
@Table(name = "aerovia")
public class AeroviaJpaEntity {

    @Id
    @Column(name = "id", length = 20)
    private String id;

    @Column(name = "origem_codigo", nullable = false, length = 10)
    private String origem;

    @Column(name = "destino_codigo", nullable = false, length = 10)
    private String destino;

    @Column(name = "distancia_km", nullable = false)
    private double distanciaKm;

    protected AeroviaJpaEntity() {
    }

    public AeroviaJpaEntity(String id, String origem, String destino, double distanciaKm) {
        this.id = id;
        this.origem = origem;
        this.destino = destino;
        this.distanciaKm = distanciaKm;
    }

    public String getId() {
        return id;
    }

    public String getOrigem() {
        return origem;
    }

    public String getDestino() {
        return destino;
    }

    public double getDistanciaKm() {
        return distanciaKm;
    }
}
