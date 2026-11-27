package br.com.planosdevoo.gestao.domain.model.frota.regras;

import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.tempo.IntervaloDeTempo;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;
import java.util.Optional;

/** Toda a utilização da aerovia deve ocorrer dentro da janela diária [abertura, fechamento). */
public record RegraJanelaHoraria(LocalTime abertura, LocalTime fechamento) implements RegraOperacao {

    public RegraJanelaHoraria {
        Objects.requireNonNull(abertura);
        Objects.requireNonNull(fechamento);
        if (!fechamento.isAfter(abertura)) {
            throw new IllegalArgumentException("fechamento deve ser posterior à abertura");
        }
    }

    @Override
    public Optional<String> verificar(Altitude altitude, IntervaloDeTempo uso) {
        LocalDateTime inicioJanela = uso.inicio().toLocalDate().atTime(abertura);
        LocalDateTime fimJanela = uso.inicio().toLocalDate().atTime(fechamento);
        if (uso.estaContidoEm(inicioJanela, fimJanela)) {
            return Optional.empty();
        }
        return Optional.of("Utilização da aerovia de " + uso.inicio().toLocalTime() + " a " + uso.fim().toLocalTime()
                + " fora da janela permitida para a categoria (" + abertura + " inclusive a " + fechamento + " exclusive).");
    }

    @Override
    public String descricao() {
        return "Utilização das aerovias somente entre " + abertura + " (inclusive) e " + fechamento + " (exclusive)";
    }
}
