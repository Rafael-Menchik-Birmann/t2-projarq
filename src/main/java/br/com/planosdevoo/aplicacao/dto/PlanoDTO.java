package br.com.planosdevoo.aplicacao.dto;

import br.com.planosdevoo.dominio.planos.SituacaoPlano;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @param executado verdadeiro para plano aprovado cuja partida já ocorreu (não pode ser cancelado)
 */
public record PlanoDTO(
        Long id,
        SituacaoPlano situacao,
        boolean executado,
        PilotoDTO piloto,
        AeronaveResumoDTO aeronave,
        String origem,
        String destino,
        LocalDateTime partidaPrevista,
        LocalDateTime chegadaAoDestino,
        List<TrechoDTO> percurso) {

    public record AeronaveResumoDTO(String prefixo, String categoria, double velocidadeCruzeiroKmh, double autonomiaKm) {
    }
}
