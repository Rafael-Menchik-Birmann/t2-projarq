package br.com.planosdevoo.gestao.domain.ports.in.usecases.planos;

import java.time.LocalDateTime;

/** Dados de um trecho informados pelo usuário. A chegada é calculada pelo sistema. */
public record TrechoCommand(String aerovia, Integer altitudePes, LocalDateTime entradaPrevista, AoChegarCommand aoChegar) {
}
