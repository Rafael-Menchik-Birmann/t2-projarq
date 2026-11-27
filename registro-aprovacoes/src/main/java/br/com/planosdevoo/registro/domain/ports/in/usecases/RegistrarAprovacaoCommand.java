package br.com.planosdevoo.registro.domain.ports.in.usecases;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/** Dados de uma aprovação recebida, já extraídos da mensagem; {@code conteudo} é o JSON original. */
public record RegistrarAprovacaoCommand(UUID eventoId, Long planoId, int versaoContrato, Instant aprovadoEm,
                                        String criador, String piloto, String aeronave, String origem,
                                        String destino, LocalDateTime partidaPrevista,
                                        LocalDateTime chegadaPrevista, int quantidadeTrechos, String conteudo) {
}
