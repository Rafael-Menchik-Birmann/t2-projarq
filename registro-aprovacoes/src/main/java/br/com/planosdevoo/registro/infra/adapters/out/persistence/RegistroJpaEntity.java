package br.com.planosdevoo.registro.infra.adapters.out.persistence;

import br.com.planosdevoo.registro.domain.model.RegistroDeAprovacao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "registro_aprovacao")
public class RegistroJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "evento_id", nullable = false, unique = true, updatable = false)
    private UUID eventoId;
    @Column(name = "plano_id", nullable = false, unique = true, updatable = false)
    private Long planoId;
    @Column(name = "versao_contrato", nullable = false)
    private int versaoContrato;
    @Column(name = "aprovado_em", nullable = false)
    private Instant aprovadoEm;
    @Column(name = "recebido_em", nullable = false)
    private Instant recebidoEm;
    @Column(nullable = false)
    private String criador;
    private String piloto;
    private String aeronave;
    @Column(nullable = false)
    private String origem;
    @Column(nullable = false)
    private String destino;
    @Column(name = "partida_prevista", nullable = false)
    private LocalDateTime partidaPrevista;
    @Column(name = "chegada_prevista")
    private LocalDateTime chegadaPrevista;
    @Column(name = "quantidade_trechos", nullable = false)
    private int quantidadeTrechos;
    @Column(nullable = false, columnDefinition = "text")
    private String conteudo;

    protected RegistroJpaEntity() {
    }

    static RegistroJpaEntity de(RegistroDeAprovacao r) {
        RegistroJpaEntity e = new RegistroJpaEntity();
        e.eventoId = r.eventoId();
        e.planoId = r.planoId();
        e.versaoContrato = r.versaoContrato();
        e.aprovadoEm = r.aprovadoEm();
        e.recebidoEm = r.recebidoEm();
        e.criador = r.criador();
        e.piloto = r.piloto();
        e.aeronave = r.aeronave();
        e.origem = r.origem();
        e.destino = r.destino();
        e.partidaPrevista = r.partidaPrevista();
        e.chegadaPrevista = r.chegadaPrevista();
        e.quantidadeTrechos = r.quantidadeTrechos();
        e.conteudo = r.conteudo();
        return e;
    }

    RegistroDeAprovacao paraDominio() {
        return new RegistroDeAprovacao(eventoId, planoId, versaoContrato, aprovadoEm, recebidoEm, criador, piloto,
                aeronave, origem, destino, partidaPrevista, chegadaPrevista, quantidadeTrechos, conteudo);
    }
}
