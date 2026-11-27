package br.com.planosdevoo.dominio.planos;

import br.com.planosdevoo.dominio.comum.RegraDeNegocioException;
import br.com.planosdevoo.dominio.rede.Vaga;
import br.com.planosdevoo.dominio.tempo.IntervaloDeTempo;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Pouso: ocupa a vaga pretendida durante a permanência e reabastece a aeronave.
 * Indicar a vaga durante a elaboração NÃO constitui reserva.
 */
@Entity
@DiscriminatorValue(Pouso.TIPO)
public class Pouso extends PassagemAeroporto {

    public static final String TIPO = "POUSO";

    @Column(name = "permanencia_min")
    private Integer permanenciaMin;

    @ManyToOne
    @JoinColumn(name = "vaga_id")
    private Vaga vaga;

    protected Pouso() {
        // JPA
    }

    public Pouso(Vaga vaga, int permanenciaMin) {
        Objects.requireNonNull(vaga, "a vaga pretendida é obrigatória no pouso");
        if (permanenciaMin < 1) {
            throw new RegraDeNegocioException("O tempo de permanência deve ser de pelo menos 1 minuto.");
        }
        this.vaga = vaga;
        this.permanenciaMin = permanenciaMin;
    }

    /** Período em que a aeronave permanece em solo ocupando a vaga. */
    public IntervaloDeTempo periodoEmSolo(LocalDateTime chegada) {
        return IntervaloDeTempo.aPartirDe(chegada, tempoEmSolo());
    }

    @Override
    public boolean reabastece() {
        return true;
    }

    @Override
    public Duration tempoEmSolo() {
        return Duration.ofMinutes(permanenciaMin);
    }

    @Override
    public String tipo() {
        return TIPO;
    }

    public int getPermanenciaMin() {
        return permanenciaMin;
    }

    public Vaga getVaga() {
        return vaga;
    }
}
