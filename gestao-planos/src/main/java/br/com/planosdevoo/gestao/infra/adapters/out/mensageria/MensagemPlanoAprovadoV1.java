package br.com.planosdevoo.gestao.infra.adapters.out.mensageria;

import br.com.planosdevoo.gestao.domain.model.eventos.AprovacaoEfetivada;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Corpo JSON da mensagem "plano aprovado", versão 1 do contrato. É a cópia dos dados da aprovação
 * no momento em que foi efetivada; não contém credenciais. O domínio não conhece este formato: o
 * evento {@link AprovacaoEfetivada} é convertido aqui, na borda de saída.
 */
@JsonInclude(JsonInclude.Include.ALWAYS)
public record MensagemPlanoAprovadoV1(
        int versaoContrato,
        String tipo,
        UUID eventoId,
        Long planoId,
        Instant aprovadoEm,
        String criador,
        Piloto piloto,
        Aeronave aeronave,
        String origem,
        String destino,
        LocalDateTime partidaPrevista,
        LocalDateTime chegadaPrevista,
        List<Trecho> trechos) {

    public record Piloto(Long id, String nome) {
    }

    public record Aeronave(String prefixo, String categoria, double velocidadeCruzeiroKmh, double autonomiaKm,
                           String companhiaAerea, String empresaManutencao,
                           Integer capacidadePassageiros, Double capacidadeCargaToneladas) {
    }

    public record Aerovia(String id, String origem, String destino, double distanciaKm) {
    }

    public record Vaga(String aeroporto, int numero) {
    }

    /** aoChegar = POUSO (com vaga e permanência) ou SOBREVOO (vaga e permanência nulas). */
    public record Trecho(int ordem, Aerovia aerovia, int altitudePes, LocalDateTime entradaPrevista,
                         LocalDateTime chegadaPrevista, String aoChegar, Vaga vaga, Integer permanenciaMin) {
    }

    public static MensagemPlanoAprovadoV1 de(AprovacaoEfetivada e) {
        AprovacaoEfetivada.AeronaveAprovada a = e.aeronave();
        return new MensagemPlanoAprovadoV1(
                TopologiaDeMensagens.VERSAO_CONTRATO, TopologiaDeMensagens.TIPO,
                e.eventoId(), e.planoId(), e.aprovadoEm(), e.criador(),
                new Piloto(e.piloto().id(), e.piloto().nome()),
                new Aeronave(a.prefixo(), a.categoria(), a.velocidadeCruzeiroKmh(), a.autonomiaKm(),
                        a.companhiaAerea(), a.empresaManutencao(), a.capacidadePassageiros(), a.capacidadeCargaToneladas()),
                e.origem(), e.destino(), e.partidaPrevista(), e.chegadaPrevista(),
                e.trechos().stream().map(t -> new Trecho(t.ordem(),
                        new Aerovia(t.aerovia(), t.origem(), t.destino(), t.distanciaKm()),
                        t.altitudePes(), t.entradaPrevista(), t.chegadaPrevista(), t.aoChegar(),
                        t.vagaAeroporto() == null ? null : new Vaga(t.vagaAeroporto(), t.vagaNumero()),
                        t.permanenciaMin())).toList());
    }
}
