package br.com.planosdevoo.gestao.domain.model.frota.regras;

import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.tempo.IntervaloDeTempo;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Somente as altitudes listadas são permitidas. */
public record RegraAltitudesPermitidas(List<Altitude> permitidas) implements RegraOperacao {

    public RegraAltitudesPermitidas {
        permitidas = List.copyOf(permitidas);
    }

    @Override
    public Optional<String> verificar(Altitude altitude, IntervaloDeTempo uso) {
        if (permitidas.contains(altitude)) {
            return Optional.empty();
        }
        return Optional.of("Altitude " + altitude + " não permitida para a categoria; permitidas: " + listar() + ".");
    }

    @Override
    public String descricao() {
        return "Somente as altitudes " + listar();
    }

    private String listar() {
        return permitidas.stream().map(a -> String.valueOf(a.pes())).collect(Collectors.joining(", ")) + " pés";
    }
}
