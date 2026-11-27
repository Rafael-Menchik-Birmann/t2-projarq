package br.com.planosdevoo.dominio.frota;

import br.com.planosdevoo.dominio.comum.RegraDeNegocioException;
import br.com.planosdevoo.dominio.frota.regras.RegraAltitudeMinima;
import br.com.planosdevoo.dominio.frota.regras.RegraOperacao;
import br.com.planosdevoo.dominio.rede.Altitude;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.List;

/** Aeronave comercial de passageiros: altitudes iguais ou superiores a 28.000 pés. */
@Entity
@DiscriminatorValue(AeronavePassageiros.CATEGORIA)
public class AeronavePassageiros extends AeronaveComercial {

    public static final String CATEGORIA = "PASSAGEIROS";

    private static final List<RegraOperacao> REGRAS = List.of(new RegraAltitudeMinima(Altitude.de(28_000)));

    @Column(name = "capacidade_passageiros")
    private Integer capacidadePassageiros;

    protected AeronavePassageiros() {
        // JPA
    }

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

    public Integer getCapacidadePassageiros() {
        return capacidadePassageiros;
    }
}
