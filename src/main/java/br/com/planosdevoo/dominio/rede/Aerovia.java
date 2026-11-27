package br.com.planosdevoo.dominio.rede;

import br.com.planosdevoo.dominio.comum.RegraDeNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.util.Objects;

/**
 * Ligação aérea ORIENTADA entre dois aeroportos.
 * <p>
 * Imutável: depois de cadastrada não pode ser alterada nem excluída (preserva os dados
 * referenciados por planos e reservas). A imutabilidade é garantida em três níveis:
 * a classe não possui setters, o Hibernate a trata como {@code @Immutable} e o banco
 * possui um gatilho que rejeita UPDATE/DELETE na tabela.
 */
@Entity
@Immutable
@Table(name = "aerovia")
public class Aerovia {

    @Id
    @Column(name = "id", length = 20)
    private String id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "origem_codigo", nullable = false)
    private Aeroporto origem;

    @ManyToOne(optional = false)
    @JoinColumn(name = "destino_codigo", nullable = false)
    private Aeroporto destino;

    @Column(name = "distancia_km", nullable = false)
    private double distanciaKm;

    protected Aerovia() {
        // JPA
    }

    public Aerovia(String id, Aeroporto origem, Aeroporto destino, double distanciaKm) {
        if (id == null || id.isBlank()) {
            throw new RegraDeNegocioException("Identificador da aerovia é obrigatório.");
        }
        Objects.requireNonNull(origem, "origem é obrigatória");
        Objects.requireNonNull(destino, "destino é obrigatório");
        if (origem.equals(destino)) {
            throw new RegraDeNegocioException("Origem e destino da aerovia devem ser aeroportos diferentes.");
        }
        if (!(distanciaKm > 0)) {
            throw new RegraDeNegocioException("A distância da aerovia deve ser positiva.");
        }
        this.id = id.trim().toUpperCase();
        this.origem = origem;
        this.destino = destino;
        this.distanciaKm = distanciaKm;
    }

    public String getId() {
        return id;
    }

    public Aeroporto getOrigem() {
        return origem;
    }

    public Aeroporto getDestino() {
        return destino;
    }

    public double getDistanciaKm() {
        return distanciaKm;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Aerovia outra)) return false;
        return id != null && id.equals(outra.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return id + " (" + origem + "→" + destino + ")";
    }
}
