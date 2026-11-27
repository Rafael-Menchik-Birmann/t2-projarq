package br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** O que ocorre ao chegar (SOBREVOO | POUSO). No pouso, a vaga é referenciada por aeroporto + número. */
@Entity
@Table(name = "passagem_aeroporto")
public class PassagemAeroportoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo;

    @Column(name = "permanencia_min")
    private Integer permanenciaMin;

    @Column(name = "vaga_aeroporto", length = 10)
    private String vagaAeroporto;

    @Column(name = "vaga_numero")
    private Integer vagaNumero;

    protected PassagemAeroportoJpaEntity() {
    }

    public PassagemAeroportoJpaEntity(String tipo, Integer permanenciaMin, String vagaAeroporto, Integer vagaNumero) {
        this.tipo = tipo;
        this.permanenciaMin = permanenciaMin;
        this.vagaAeroporto = vagaAeroporto;
        this.vagaNumero = vagaNumero;
    }

    public String getTipo() {
        return tipo;
    }

    public Integer getPermanenciaMin() {
        return permanenciaMin;
    }

    public String getVagaAeroporto() {
        return vagaAeroporto;
    }

    public Integer getVagaNumero() {
        return vagaNumero;
    }
}
