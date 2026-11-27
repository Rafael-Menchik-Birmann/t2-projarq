package br.com.planosdevoo.gestao.domain.model.frota;

import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;
import br.com.planosdevoo.gestao.domain.model.frota.regras.RegraAltitudeMinima;
import br.com.planosdevoo.gestao.domain.model.frota.regras.RegraOperacao;
import br.com.planosdevoo.gestao.domain.model.rede.Altitude;

import java.util.List;

/** Aeronave comercial de passageiros: altitudes iguais ou superiores a 28.000 pés. */
public class AeronavePassageiros extends AeronaveComercial {

    public static final String CATEGORIA = "PASSAGEIROS";

    private static final List<RegraOperacao> REGRAS = List.of(new RegraAltitudeMinima(Altitude.de(28_000)));

    private final int capacidadePassageiros;

    public AeronavePassageiros(String prefixo, double velocidadeCruzeiroKmh, double autonomiaKm,
                               String companhiaAerea, int capacidadePassageiros) {
        super(prefixo, velocidadeCruzeiroKmh, autonomiaKm, companhiaAerea);
        if (capacidadePassageiros <= 0) {
            throw new RegraDeNegocioException("A capacidade de passageiros deve ser positiva.");
        }
        this.capacidadePassageiros = capacidadePassageiros;
    }

    @Override
    public String categoria() {
        return CATEGORIA;
    }

    @Override
    public List<RegraOperacao> regrasDeOperacao() {
        return REGRAS;
    }

    public int getCapacidadePassageiros() {
        return capacidadePassageiros;
    }
}
