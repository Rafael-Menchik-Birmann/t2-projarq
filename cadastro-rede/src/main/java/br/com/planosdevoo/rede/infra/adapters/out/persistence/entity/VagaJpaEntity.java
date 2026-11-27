package br.com.planosdevoo.rede.infra.adapters.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "vaga")
public class VagaJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero", nullable = false)
    private int numero;

    @ManyToOne(optional = false)
    @JoinColumn(name = "aeroporto_codigo", nullable = false)
    private AeroportoJpaEntity aeroporto;

    protected VagaJpaEntity() {
    }

    VagaJpaEntity(AeroportoJpaEntity aeroporto, int numero) {
        this.aeroporto = aeroporto;
        this.numero = numero;
    }

    public int getNumero() {
        return numero;
    }
}
