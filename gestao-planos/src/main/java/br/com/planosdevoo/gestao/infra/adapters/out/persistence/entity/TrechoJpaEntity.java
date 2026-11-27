package br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Trecho persistido. Guarda o identificador da aerovia e uma CÓPIA dos dados usados (origem, destino,
 * distância) — sem chave estrangeira para o cadastro da rede, que pertence a outro serviço.
 */
@Entity
@Table(name = "trecho")
public class TrechoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plano_id", nullable = false)
    private PlanoDeVooJpaEntity plano;

    @Column(name = "ordem", nullable = false)
    private int ordem;

    @Column(name = "aerovia_id", nullable = false, length = 20)
    private String aeroviaId;

    @Column(name = "aerovia_origem", nullable = false, length = 10)
    private String aeroviaOrigem;

    @Column(name = "aerovia_destino", nullable = false, length = 10)
    private String aeroviaDestino;

    @Column(name = "distancia_km", nullable = false)
    private double distanciaKm;

    @Column(name = "altitude_pes", nullable = false)
    private int altitudePes;

    @Column(name = "entrada_prevista", nullable = false)
    private LocalDateTime entradaPrevista;

    @Column(name = "chegada_prevista", nullable = false)
    private LocalDateTime chegadaPrevista;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, optional = false)
    @JoinColumn(name = "passagem_id", nullable = false)
    private PassagemAeroportoJpaEntity passagem;

    protected TrechoJpaEntity() {
    }

    public TrechoJpaEntity(int ordem, String aeroviaId, String aeroviaOrigem, String aeroviaDestino, double distanciaKm,
                           int altitudePes, LocalDateTime entradaPrevista, LocalDateTime chegadaPrevista,
                           PassagemAeroportoJpaEntity passagem) {
        this.ordem = ordem;
        this.aeroviaId = aeroviaId;
        this.aeroviaOrigem = aeroviaOrigem;
        this.aeroviaDestino = aeroviaDestino;
        this.distanciaKm = distanciaKm;
        this.altitudePes = altitudePes;
        this.entradaPrevista = entradaPrevista;
        this.chegadaPrevista = chegadaPrevista;
        this.passagem = passagem;
    }

    void pertencerA(PlanoDeVooJpaEntity plano) {
        this.plano = plano;
    }

    public int getOrdem() {
        return ordem;
    }

    public String getAeroviaId() {
        return aeroviaId;
    }

    public String getAeroviaOrigem() {
        return aeroviaOrigem;
    }

    public String getAeroviaDestino() {
        return aeroviaDestino;
    }

    public double getDistanciaKm() {
        return distanciaKm;
    }

    public int getAltitudePes() {
        return altitudePes;
    }

    public LocalDateTime getEntradaPrevista() {
        return entradaPrevista;
    }

    public LocalDateTime getChegadaPrevista() {
        return chegadaPrevista;
    }

    public PassagemAeroportoJpaEntity getPassagem() {
        return passagem;
    }
}
