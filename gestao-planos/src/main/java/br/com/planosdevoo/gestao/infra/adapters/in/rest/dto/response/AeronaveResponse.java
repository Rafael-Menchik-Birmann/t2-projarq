package br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AeronaveResponse(String prefixo, String categoria, double velocidadeCruzeiroKmh, double autonomiaKm,
                               double limiteSemReabastecerKm, String empresaManutencao, String companhiaAerea,
                               Integer capacidadePassageiros, Double capacidadeCargaToneladas, List<String> regrasDeOperacao) {
}
