package br.com.planosdevoo.dominio.rede;

import br.com.planosdevoo.dominio.comum.RegraDeNegocioException;

import java.util.List;
import java.util.stream.IntStream;

/**
 * Value object: altitude de voo em pés. Faixa permitida: 25.000 a 35.000 pés,
 * inclusive, em incrementos de 1.000 pés.
 */
public record Altitude(int pes) implements Comparable<Altitude> {

    public static final int MINIMA = 25_000;
    public static final int MAXIMA = 35_000;
    public static final int INCREMENTO = 1_000;

    public Altitude {
        if (pes < MINIMA || pes > MAXIMA || pes % INCREMENTO != 0) {
            throw new RegraDeNegocioException(
                    "Altitude inválida: " + pes + " pés. Permitido de " + MINIMA + " a " + MAXIMA
                            + " pés, em incrementos de " + INCREMENTO + ".");
        }
    }

    public static Altitude de(int pes) {
        return new Altitude(pes);
    }

    /** Todas as altitudes previstas, em ordem crescente. */
    public static List<Altitude> todas() {
        return IntStream.iterate(MINIMA, p -> p <= MAXIMA, p -> p + INCREMENTO)
                .mapToObj(Altitude::new)
                .toList();
    }

    @Override
    public int compareTo(Altitude outra) {
        return Integer.compare(pes, outra.pes);
    }

    @Override
    public String toString() {
        return pes + " pés";
    }
}
