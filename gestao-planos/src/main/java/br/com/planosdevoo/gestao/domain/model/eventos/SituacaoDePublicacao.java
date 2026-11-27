package br.com.planosdevoo.gestao.domain.model.eventos;

import java.time.Instant;
import java.util.UUID;

/**
 * Situação da comunicação de uma aprovação ao registro: PENDENTE (intenção registrada, ainda sem
 * confirmação do broker) ou PUBLICADA (o broker confirmou o recebimento). Publicada NÃO significa que o
 * serviço de registro já gravou a aprovação — isso é verificado na API do próprio registro.
 */
public record SituacaoDePublicacao(UUID eventoId, Long planoId, Estado estado, int tentativas, String ultimoErro,
                                   Instant registradaEm, Instant publicadaEm, int reenvios) {

    public enum Estado { PENDENTE, PUBLICADA }
}
