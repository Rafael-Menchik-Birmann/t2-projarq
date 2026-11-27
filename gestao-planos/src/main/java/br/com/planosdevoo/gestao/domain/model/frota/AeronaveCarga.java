package br.com.planosdevoo.gestao.domain.model.frota;

import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;
import br.com.planosdevoo.gestao.domain.model.frota.regras.RegraJanelaHoraria;
import br.com.planosdevoo.gestao.domain.model.frota.regras.RegraOperacao;

import java.time.LocalTime;
import java.util.List;

/** Aeronave comercial de carga: todo o uso da aerovia entre 00:00 (inclusive) e 06:00 (exclusive). */
public class AeronaveCarga extends AeronaveComercial {

    public static final String CATEGORIA = "CARGA";

    private static final List<RegraOperacao> REGRAS = List.of(new RegraJanelaHoraria(LocalTime.MIDNIGHT, LocalTime.of(6, 0)));

    private final double capacidadeCargaToneladas;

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

    public double getCapacidadeCargaToneladas() {
        return capacidadeCargaToneladas;
    }
}
