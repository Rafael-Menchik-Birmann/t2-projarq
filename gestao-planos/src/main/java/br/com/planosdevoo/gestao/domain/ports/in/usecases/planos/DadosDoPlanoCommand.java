package br.com.planosdevoo.gestao.domain.ports.in.usecases.planos;

import java.time.LocalDateTime;

/** Dados gerais do plano (criação e alteração). Origem e destino são códigos de aeroportos do cadastro. */
public record DadosDoPlanoCommand(Long pilotoId, String aeronave, String origem, String destino,
                                  LocalDateTime partidaPrevista) {
}
