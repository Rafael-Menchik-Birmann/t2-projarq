package br.com.planosdevoo.rede.domain.model;

import br.com.planosdevoo.rede.domain.model.excecoes.RegraDeNegocioException;

import java.util.Objects;

/**
 * Ligação aérea ORIENTADA entre dois aeroportos. Imutável: depois de cadastrada não pode ser
 * alterada nem excluída (não há operação para isso, e o banco o impede).
 */
public final class Aerovia {

    private final String id;
    private final String origem;
    private final String destino;
    private final double distanciaKm;

    public Aerovia(String id, String origem, String destino, double distanciaKm) {
        if (id == null || id.isBlank()) {
            throw new RegraDeNegocioException("Identificador da aerovia é obrigatório.");
        }
        Objects.requireNonNull(origem, "origem é obrigatória");
        Objects.requireNonNull(destino, "destino é obrigatório");
        if (origem.equalsIgnoreCase(destino)) {
            throw new RegraDeNegocioException("Origem e destino da aerovia devem ser aeroportos diferentes.");
        }
        if (!(distanciaKm > 0)) {
            throw new RegraDeNegocioException("A distância da aerovia deve ser positiva.");
        }
        this.id = id.trim().toUpperCase();
        this.origem = origem.trim().toUpperCase();
        this.destino = destino.trim().toUpperCase();
        this.distanciaKm = distanciaKm;
    }

    public String getId() {
        return id;
    }

    public String getOrigem() {
        return origem;
    }

    public String getDestino() {
        return destino;
    }

    public double getDistanciaKm() {
        return distanciaKm;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Aerovia outra && id.equals(outra.id));
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
