package br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response;

import br.com.planosdevoo.gestao.domain.model.eventos.SituacaoDePublicacao;

import java.time.Instant;
import java.util.UUID;

/** Diagnóstico do outbox. PUBLICADA = confirmada pelo broker (não implica que o registro já gravou). */
public record PublicacaoResponse(UUID eventoId, Long planoId, String estado, int tentativas, int reenvios,
                                 String ultimoErro, Instant registradaEm, Instant publicadaEm) {

    public static PublicacaoResponse de(SituacaoDePublicacao s) {
        return new PublicacaoResponse(s.eventoId(), s.planoId(), s.estado().name(), s.tentativas(), s.reenvios(),
                s.ultimoErro(), s.registradaEm(), s.publicadaEm());
    }
}
