package br.com.planosdevoo.dominio.rede;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.Objects;

/** Vaga de estacionamento de um aeroporto, identificada pelo número dentro do aeroporto. */
@Entity
@Table(name = "vaga")
public class Vaga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero", nullable = false)
    private int numero;

    @ManyToOne(optional = false)
    @JoinColumn(name = "aeroporto_codigo", nullable = false)
    private Aeroporto aeroporto;

    protected Vaga() {
        // JPA
    }

    Vaga(Aeroporto aeroporto, int numero) {
        this.aeroporto = aeroporto;
        this.numero = numero;
    }

    public Long getId() {
        return id;
    }

    public int getNumero() {
        return numero;
    }

    public Aeroporto getAeroporto() {
        return aeroporto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vaga outra)) return false;
        return numero == outra.getNumero() && Objects.equals(aeroporto, outra.getAeroporto());
    }

    @Override
    public int hashCode() {
        return Objects.hash(aeroporto, numero);
    }

    @Override
    public String toString() {
        return aeroporto + "#" + numero;
    }
}
