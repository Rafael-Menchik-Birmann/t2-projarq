package br.com.planosdevoo.registro.domain.model;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Registro histórico de uma aprovação efetivada. Imutável: guarda os dados principais para consulta e a
 * CÓPIA INTEGRAL do conteúdo recebido ({@code conteudo}, JSON do contrato), sem depender de outros serviços.
 * Identidade de negócio: o {@code eventoId} (e, por consequência, o {@code planoId} — um plano é aprovado
 * no máximo uma vez).
 */
public record RegistroDeAprovacao(
        UUID eventoId,
        Long planoId,
        int versaoContrato,
        Instant aprovadoEm,
        Instant recebidoEm,
        String criador,
        String piloto,
        String aeronave,
        String origem,
        String destino,
        LocalDateTime partidaPrevista,
        LocalDateTime chegadaPrevista,
        int quantidadeTrechos,
        String conteudo) {

    public RegistroDeAprovacao {
        exigir(eventoId, "eventoId");
        exigir(planoId, "planoId");
        exigir(aprovadoEm, "aprovadoEm");
        exigir(recebidoEm, "recebidoEm");
        exigir(criador, "criador");
        exigir(origem, "origem");
        exigir(destino, "destino");
        exigir(partidaPrevista, "partidaPrevista");
        exigir(conteudo, "conteudo");
        if (quantidadeTrechos < 1) {
            throw new ConteudoInvalidoException("uma aprovação tem pelo menos um trecho");
        }
    }

    private static void exigir(Object valor, String campo) {
        if (valor == null || (valor instanceof String s && s.isBlank())) {
            throw new ConteudoInvalidoException("campo obrigatório ausente: " + campo);
        }
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof RegistroDeAprovacao r && r.eventoId.equals(eventoId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(eventoId);
    }
}
