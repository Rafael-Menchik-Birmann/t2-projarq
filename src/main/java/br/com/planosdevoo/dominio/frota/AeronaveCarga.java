package br.com.planosdevoo.dominio.frota;

import br.com.planosdevoo.dominio.comum.RegraDeNegocioException;
import br.com.planosdevoo.dominio.frota.regras.RegraJanelaHoraria;
import br.com.planosdevoo.dominio.frota.regras.RegraOperacao;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalTime;
import java.util.List;

/**
 * Aeronave comercial de carga: qualquer altitude prevista, mas toda a utilização da
 * aerovia deve ocorrer entre 00:00 (inclusive) e 06:00 (exclusive).
 */
@Entity
@DiscriminatorValue(AeronaveCarga.CATEGORIA)
public class AeronaveCarga extends AeronaveComercial {

    public static final String CATEGORIA = "CARGA";

    private static final List<RegraOperacao> REGRAS = List.of(new RegraJanelaHoraria(LocalTime.MIDNIGHT, LocalTime.of(6, 0)));

    @Column(name = "capacidade_carga_toneladas")
    private Double capacidadeCargaToneladas;

    protected AeronaveCarga() {
        // JPA
    }

    public AeronaveCarga(String prefixo, double velocidadeCruzeiroKmh, double autonomiaKm,
                         String companhiaAerea, double capacidadeCargaToneladas) {
        super(prefixo, velocidadeCruzeiroKmh, autonomiaKm, companhiaAerea);
        if (!(capacidadeCargaToneladas > 0)) {
            throw new RegraDeNegocioException("A capacidade de carga deve ser positiva.");
        }
        this.capacidadeCargaToneladas = capacidadeCargaToneladas;
    }

    @Override
    public String categoria() {
        return CATEGORIA;
    }

    @Override
    public List<RegraOperacao> regrasDeOperacao() {
        return REGRAS;
    }

    public Double getCapacidadeCargaToneladas() {
        return capacidadeCargaToneladas;
    }
}
