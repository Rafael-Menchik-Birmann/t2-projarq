package br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response;

import br.com.planosdevoo.gestao.domain.model.planos.SituacaoPlano;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

/** @param executado verdadeiro para plano aprovado cuja partida já ocorreu (não pode ser cancelado) */
public record PlanoResponse(Long id, SituacaoPlano situacao, boolean executado, String criador, PilotoResponse piloto,
                            AeronaveResumo aeronave, String origem, String destino, LocalDateTime partidaPrevista,
                            LocalDateTime chegadaAoDestino, Instant aprovadoEm, List<TrechoResponse> percurso) {

    public record AeronaveResumo(String prefixo, String categoria, double velocidadeCruzeiroKmh, double autonomiaKm) {
    }
}
