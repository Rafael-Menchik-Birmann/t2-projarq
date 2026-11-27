package br.com.planosdevoo.gestao.domain.model.rede;

import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;

import java.util.Objects;

/**
 * Visão da gestão de planos sobre uma aerovia do cadastro da rede: identificador, origem,
 * destino e distância. É um value object: a gestão não é dona do cadastro, apenas guarda,
 * em cada trecho, uma cópia dos dados que usou (as aerovias são imutáveis no cadastro).
 */
public record DadosDaAerovia(String id, String origem, String destino, double distanciaKm) {

    public DadosDaAerovia {
        Objects.requireNonNull(id, "id da aerovia");
        Objects.requireNonNull(origem, "origem da aerovia");
        Objects.requireNonNull(destino, "destino da aerovia");
        if (!(distanciaKm > 0)) {
            throw new RegraDeNegocioException("A distância da aerovia " + id + " deve ser positiva.");
        }
    }

    @Override
    public String toString() {
        return id + " (" + origem + "→" + destino + ")";
    }
}
