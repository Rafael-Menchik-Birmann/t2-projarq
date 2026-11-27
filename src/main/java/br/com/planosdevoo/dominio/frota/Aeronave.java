package br.com.planosdevoo.dominio.frota;

import br.com.planosdevoo.dominio.comum.RegraDeNegocioException;
import br.com.planosdevoo.dominio.frota.regras.RegraOperacao;
import br.com.planosdevoo.dominio.rede.Altitude;
import br.com.planosdevoo.dominio.tempo.IntervaloDeTempo;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Aeronave genérica. Cada categoria (subclasse) declara suas informações próprias e
 * suas {@link RegraOperacao regras de operação} — padrão Strategy. Uma nova categoria
 * é uma nova subclasse; uma nova regra é uma nova implementação de {@link RegraOperacao}.
 */
@Entity
@Table(name = "aeronave")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "categoria", discriminatorType = DiscriminatorType.STRING, length = 30)
public abstract class Aeronave {

    /** Margem de segurança: a distância sem reabastecer não pode passar de 85% da autonomia. */
    public static final BigDecimal FATOR_AUTONOMIA_UTIL = new BigDecimal("0.85");

    @Id
    @Column(name = "prefixo", length = 10)
    private String prefixo;

    @Column(name = "velocidade_cruzeiro_kmh", nullable = false)
    private double velocidadeCruzeiroKmh;

    @Column(name = "autonomia_km", nullable = false)
    private double autonomiaKm;

    protected Aeronave() {
        // JPA
    }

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

    /** Nome da categoria (coincide com o discriminador persistido). */
    public abstract String categoria();

    /** Regras de operação aplicáveis a esta categoria. */
    public abstract List<RegraOperacao> regrasDeOperacao();

    /**
     * Tempo para percorrer a distância à velocidade de cruzeiro constante.
     * O resultado é arredondado para cima ao minuto inteiro (decisão de projeto: os horários
     * do plano são expressos em minutos e o arredondamento para cima é conservador para a
     * ocupação dos recursos).
     */
    public Duration tempoDeVoo(double distanciaKm) {
        BigDecimal minutos = BigDecimal.valueOf(distanciaKm)
                .multiply(BigDecimal.valueOf(60))
                .divide(BigDecimal.valueOf(velocidadeCruzeiroKmh), 0, RoundingMode.CEILING);
        return Duration.ofMinutes(minutos.longValueExact());
    }

    /** Distância máxima permitida desde o último abastecimento (85% da autonomia nominal). */
    public double limiteSemReabastecerKm() {
        return BigDecimal.valueOf(autonomiaKm).multiply(FATOR_AUTONOMIA_UTIL).doubleValue();
    }

    /** Verifica todas as regras da categoria; devolve as mensagens das regras violadas. */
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
        return prefixo != null && prefixo.equals(outra.getPrefixo());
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
