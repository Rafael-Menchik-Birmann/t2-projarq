package br.com.planosdevoo.gestao.domain.model.planos;

import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;
import br.com.planosdevoo.gestao.domain.model.rede.VagaRef;
import br.com.planosdevoo.gestao.domain.model.tempo.IntervaloDeTempo;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Pouso: ocupa a vaga pretendida durante a permanência e reabastece a aeronave.
 * Indicar a vaga durante a elaboração NÃO constitui reserva.
 */
public record Pouso(VagaRef vaga, int permanenciaMin) implements PassagemAeroporto {

    public static final String TIPO = "POUSO";

    public Pouso {
        Objects.requireNonNull(vaga, "a vaga pretendida é obrigatória no pouso");
        if (permanenciaMin < 1) {
            throw new RegraDeNegocioException("O tempo de permanência deve ser de pelo menos 1 minuto.");
        }
    }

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
}
