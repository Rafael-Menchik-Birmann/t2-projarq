package br.com.planosdevoo.gestao.infra.adapters.out.mensageria;

import br.com.planosdevoo.gestao.domain.model.eventos.SituacaoDePublicacao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * Linha do OUTBOX TRANSACIONAL: a intenção de enviar a mensagem, gravada na MESMA transação da aprovação.
 * PENDENTE = ainda sem confirmação do broker; PUBLICADA = o broker confirmou (publisher confirm, ack).
 */
@Entity
@Table(name = "outbox_aprovacao")
public class OutboxAprovacaoJpaEntity {

    private static final Duration ESPERA_MAXIMA = Duration.ofSeconds(15);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "evento_id", nullable = false, updatable = false)
    private UUID eventoId;
    @Column(name = "plano_id", nullable = false, updatable = false)
    private Long planoId;
    @Column(name = "versao_contrato", nullable = false)
    private int versaoContrato;
    @Column(nullable = false)
    private String tipo;
    @Column(nullable = false, columnDefinition = "text")
    private String payload;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SituacaoDePublicacao.Estado estado;
    @Column(nullable = false)
    private int tentativas;
    @Column(nullable = false)
    private int reenvios;
    @Column(name = "ultimo_erro")
    private String ultimoErro;
    @Column(name = "registrada_em", nullable = false)
    private Instant registradaEm;
    @Column(name = "proxima_tentativa_em", nullable = false)
    private Instant proximaTentativaEm;
    @Column(name = "publicada_em")
    private Instant publicadaEm;

    protected OutboxAprovacaoJpaEntity() {
    }

    public void registrarTentativa() {
        tentativas++;
    }

    public void marcarPublicada(Instant agora) {
        estado = SituacaoDePublicacao.Estado.PUBLICADA;
        publicadaEm = agora;
        ultimoErro = null;
    }

    /** Mantém PENDENTE e agenda nova tentativa com espera crescente (2, 4, 8 … até 15 s). */
    public void registrarFalha(String erro, Instant agora) {
        ultimoErro = erro == null ? "erro desconhecido" : erro.substring(0, Math.min(erro.length(), 1000));
        long segundos = Math.min(ESPERA_MAXIMA.toSeconds(), 1L << Math.min(tentativas, 10));
        proximaTentativaEm = agora.plusSeconds(segundos);
    }

    public SituacaoDePublicacao paraDominio() {
        return new SituacaoDePublicacao(eventoId, planoId, estado, tentativas, ultimoErro, registradaEm, publicadaEm, reenvios);
    }

    public Long getId() {
        return id;
    }

    public UUID getEventoId() {
        return eventoId;
    }

    public Long getPlanoId() {
        return planoId;
    }

    public int getVersaoContrato() {
        return versaoContrato;
    }

    public String getTipo() {
        return tipo;
    }

    public String getPayload() {
        return payload;
    }

    public int getTentativas() {
        return tentativas;
    }
}
