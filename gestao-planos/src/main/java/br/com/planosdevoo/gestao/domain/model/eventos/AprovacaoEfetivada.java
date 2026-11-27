package br.com.planosdevoo.gestao.domain.model.eventos;

import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.planos.Pouso;
import br.com.planosdevoo.gestao.domain.model.planos.SituacaoPlano;
import br.com.planosdevoo.gestao.domain.model.planos.Trecho;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Evento de domínio: a aprovação de um plano foi efetivada (reservas gravadas e situação APROVADO).
 * Carrega uma cópia dos dados do plano naquele momento, suficiente para o registro histórico.
 * <p>
 * O identificador do evento é DETERMINÍSTICO ({@link #idDoEvento(Long)}): um plano é aprovado no máximo
 * uma vez, então o mesmo plano sempre gera o mesmo evento — o que torna idempotentes tanto o registro
 * da intenção de envio quanto o consumo pelo serviço de registro.
 */
public record AprovacaoEfetivada(
        UUID eventoId,
        Long planoId,
        Instant aprovadoEm,
        String criador,
        PilotoAprovado piloto,
        AeronaveAprovada aeronave,
        String origem,
        String destino,
        LocalDateTime partidaPrevista,
        LocalDateTime chegadaPrevista,
        List<TrechoAprovado> trechos) {

    public record PilotoAprovado(Long id, String nome) {
    }

    public record AeronaveAprovada(String prefixo, String categoria, double velocidadeCruzeiroKmh, double autonomiaKm) {
    }

    public record TrechoAprovado(int ordem, String aerovia, String origem, String destino, double distanciaKm,
                                 int altitudePes, LocalDateTime entradaPrevista, LocalDateTime chegadaPrevista,
                                 String aoChegar, String vagaAeroporto, Integer vagaNumero, Integer permanenciaMin) {
    }

    public AprovacaoEfetivada {
        trechos = List.copyOf(trechos);
    }

    public static UUID idDoEvento(Long planoId) {
        return UUID.nameUUIDFromBytes(("plano-aprovado:" + planoId).getBytes(StandardCharsets.UTF_8));
    }

    public static AprovacaoEfetivada de(PlanoDeVoo plano) {
        if (plano.getSituacao() != SituacaoPlano.APROVADO && plano.getSituacao() != SituacaoPlano.CANCELADO) {
            throw new RegraDeNegocioException("Só há evento de aprovação para plano que foi aprovado (plano "
                    + plano.getId() + " está " + plano.getSituacao() + ").");
        }
        List<TrechoAprovado> trechos = plano.getPercurso().stream().map(AprovacaoEfetivada::trecho).toList();
        return new AprovacaoEfetivada(
                idDoEvento(plano.getId()),
                plano.getId(),
                plano.getAprovadoEm(),
                plano.getCriador(),
                new PilotoAprovado(plano.getPiloto().getId(), plano.getPiloto().getNome()),
                new AeronaveAprovada(plano.getAeronave().getPrefixo(), plano.getAeronave().categoria(),
                        plano.getAeronave().getVelocidadeCruzeiroKmh(), plano.getAeronave().getAutonomiaKm()),
                plano.getOrigem(),
                plano.getDestino(),
                plano.getPartidaPrevista(),
                plano.chegadaAoDestino().orElse(null),
                trechos);
    }

    private static TrechoAprovado trecho(Trecho t) {
        Pouso pouso = t.getAoChegar() instanceof Pouso p ? p : null;
        return new TrechoAprovado(t.getOrdem(), t.getAerovia().id(), t.origem(), t.destino(), t.getAerovia().distanciaKm(),
                t.getAltitude().pes(), t.getEntradaPrevista(), t.getChegada(), t.getAoChegar().tipo(),
                pouso == null ? null : pouso.vaga().aeroporto(),
                pouso == null ? null : pouso.vaga().numero(),
                pouso == null ? null : pouso.permanenciaMin());
    }
}
