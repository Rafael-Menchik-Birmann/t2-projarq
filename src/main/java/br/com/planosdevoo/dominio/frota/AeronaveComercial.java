package br.com.planosdevoo.dominio.frota;

import br.com.planosdevoo.dominio.comum.RegraDeNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;

/** Aeronave comercial: operada por uma companhia aérea. */
@Entity
public abstract class AeronaveComercial extends Aeronave {

    @Column(name = "companhia_aerea")
    private String companhiaAerea;

    protected AeronaveComercial() {
        // JPA
    }

    protected AeronaveComercial(String prefixo, double velocidadeCruzeiroKmh, double autonomiaKm, String companhiaAerea) {
        super(prefixo, velocidadeCruzeiroKmh, autonomiaKm);
        if (companhiaAerea == null || companhiaAerea.isBlank()) {
            throw new RegraDeNegocioException("A companhia aérea é obrigatória.");
        }
        this.companhiaAerea = companhiaAerea.trim();
    }

    public String getCompanhiaAerea() {
        return companhiaAerea;
    }
}
