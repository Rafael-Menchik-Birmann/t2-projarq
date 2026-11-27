package br.com.planosdevoo.gestao.domain.model.frota;

import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;
import br.com.planosdevoo.gestao.domain.model.frota.regras.RegraOperacao;
import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.tempo.IntervaloDeTempo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Aeronave genérica. Cada categoria (subclasse) declara suas informações próprias e suas
 * {@link RegraOperacao regras de operação} (padrão Strategy).
 */
public abstract class Aeronave {

    /** Margem de segurança: a distância sem reabastecer não pode passar de 85% da autonomia. */
    public static final BigDecimal FATOR_AUTONOMIA_UTIL = new BigDecimal("0.85");

    private final String prefixo;
    private final double velocidadeCruzeiroKmh;
    private final double autonomiaKm;

    protected Aeronave(String prefixo, double velocidadeCruzeiroKmh, double autonomiaKm) {
        if (prefixo == null || prefixo.isBlank()) {
            throw new RegraDeNegocioException("Prefixo da aeronave é obrigatório.");
        }
        if (!(velocidadeCruzeiroKmh > 0)) {
            throw new RegraDeNegocioException("A velocidade de cruzeiro deve ser positiva.");
        }
        if (!(autonomiaKm > 0)) {
            throw new RegraDeNegocioException("A autonomia deve ser positiva.");
        }
        this.prefixo = prefixo.trim().toUpperCase();
        this.velocidadeCruzeiroKmh = velocidadeCruzeiroKmh;
        this.autonomiaKm = autonomiaKm;
    }

    public abstract String categoria();

    public abstract List<RegraOperacao> regrasDeOperacao();

    /** Tempo à velocidade de cruzeiro, arredondado para cima ao minuto inteiro. */
    public Duration tempoDeVoo(double distanciaKm) {
        BigDecimal minutos = BigDecimal.valueOf(distanciaKm)
                .multiply(BigDecimal.valueOf(60))
                .divide(BigDecimal.valueOf(velocidadeCruzeiroKmh), 0, RoundingMode.CEILING);
        return Duration.ofMinutes(minutos.longValueExact());
    }

    public double limiteSemReabastecerKm() {
        return BigDecimal.valueOf(autonomiaKm).multiply(FATOR_AUTONOMIA_UTIL).doubleValue();
    }

    public List<String> verificarOperacao(Altitude altitude, IntervaloDeTempo uso) {
        return regrasDeOperacao().stream()
                .map(regra -> regra.verificar(altitude, uso))
                .flatMap(Optional::stream)
                .toList();
    }

    public String getPrefixo() {
        return prefixo;
    }

    public double getVelocidadeCruzeiroKmh() {
        return velocidadeCruzeiroKmh;
    }

    public double getAutonomiaKm() {
        return autonomiaKm;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Aeronave outra)) return false;
        return prefixo.equals(outra.prefixo);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(prefixo);
    }

    @Override
    public String toString() {
        return prefixo + " (" + categoria() + ")";
    }
}
