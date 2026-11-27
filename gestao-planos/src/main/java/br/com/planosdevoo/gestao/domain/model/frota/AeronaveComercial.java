package br.com.planosdevoo.gestao.domain.model.frota;

import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;

/** Aeronave comercial: operada por uma companhia aérea. */
public abstract class AeronaveComercial extends Aeronave {

    private final String companhiaAerea;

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
