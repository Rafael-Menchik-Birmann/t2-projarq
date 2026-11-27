package br.com.planosdevoo.aplicacao.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

/**
 * @param duracaoMin               calculada: distância / velocidade de cruzeiro (arredondada para cima ao minuto)
 * @param chegadaPrevista          calculada: entrada + duração
 * @param entradaEsperadaNaProxima chegada (+ permanência, se houver pouso): horário em que deve começar o trecho seguinte
 */
public record TrechoDTO(
        int ordem,
        String aerovia,
        String origem,
        String destino,
        double distanciaKm,
        int altitudePes,
        LocalDateTime entradaPrevista,
        long duracaoMin,
        LocalDateTime chegadaPrevista,
        AoChegarDetalheDTO aoChegar,
        LocalDateTime entradaEsperadaNaProxima) {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record AoChegarDetalheDTO(String tipo, String aeroporto, Integer vaga, Integer permanenciaMin,
                                     LocalDateTime inicioEmSolo, LocalDateTime fimEmSolo) {
    }
}
