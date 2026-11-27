package br.com.planosdevoo.gestao.domain.model.frota.regras;

import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.tempo.IntervaloDeTempo;

import java.util.Objects;
import java.util.Optional;

/** Altitudes iguais ou superiores a um mínimo. */
public record RegraAltitudeMinima(Altitude minima) implements RegraOperacao {

    public RegraAltitudeMinima {
        Objects.requireNonNull(minima);
    }

    @Override
    public Optional<String> verificar(Altitude altitude, IntervaloDeTempo uso) {
        if (altitude.compareTo(minima) >= 0) {
            return Optional.empty();
        }
        return Optional.of("Altitude " + altitude + " abaixo do mínimo de " + minima + " exigido para a categoria.");
    }

    @Override
    public String descricao() {
        return "Altitudes iguais ou superiores a " + minima;
    }
}
