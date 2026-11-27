package br.com.planosdevoo.dominio.planos;

import br.com.planosdevoo.dominio.comum.RegraDeNegocioException;
import br.com.planosdevoo.dominio.rede.Aeroporto;
import br.com.planosdevoo.dominio.rede.Aerovia;
import br.com.planosdevoo.dominio.rede.Altitude;
import br.com.planosdevoo.dominio.tempo.IntervaloDeTempo;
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

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Optional;

/**
 * Trecho do percurso: aerovia, altitude, horário previsto de entrada (informados pelo
 * usuário) e o que ocorre ao chegar ao destino da aerovia. O horário de chegada é
 * DERIVADO pelo sistema: chegada = entrada + distância / velocidade de cruzeiro.
 */
@Entity
@Table(name = "trecho")
public class Trecho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plano_id", nullable = false)
    private PlanoDeVoo plano;

    @Column(name = "ordem", nullable = false)
    private int ordem;

    @ManyToOne(optional = false)
    @JoinColumn(name = "aerovia_id", nullable = false)
    private Aerovia aerovia;

    @Column(name = "altitude_pes", nullable = false)
    private int altitudePes;

    @Column(name = "entrada_prevista", nullable = false)
    private LocalDateTime entradaPrevista;

    /** Valor derivado, mantido persistido para preservar o plano como estava ao ser aprovado. */
    @Column(name = "chegada_prevista", nullable = false)
    private LocalDateTime chegadaPrevista;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, optional = false)
    @JoinColumn(name = "passagem_id", nullable = false)
    private PassagemAeroporto aoChegar;

    protected Trecho() {
        // JPA
    }

    public Trecho(Aerovia aerovia, Altitude altitude, LocalDateTime entradaPrevista, PassagemAeroporto aoChegar) {
        definir(aerovia, altitude, entradaPrevista, aoChegar);
    }

    private void definir(Aerovia aerovia, Altitude altitude, LocalDateTime entradaPrevista, PassagemAeroporto aoChegar) {
        Objects.requireNonNull(aerovia, "a aerovia é obrigatória");
        Objects.requireNonNull(altitude, "a altitude é obrigatória");
        Objects.requireNonNull(entradaPrevista, "o horário previsto de entrada é obrigatório");
        Objects.requireNonNull(aoChegar, "é obrigatório informar o que ocorre ao chegar (SOBREVOO ou POUSO)");
        if (!entradaPrevista.equals(entradaPrevista.truncatedTo(ChronoUnit.MINUTES))) {
            throw new RegraDeNegocioException("Os horários do plano são expressos em minutos inteiros (sem segundos).");
        }
        if (aoChegar instanceof Pouso pouso && !pouso.getVaga().getAeroporto().equals(aerovia.getDestino())) {
            throw new RegraDeNegocioException("A vaga " + pouso.getVaga() + " não pertence ao aeroporto de destino da aerovia "
                    + aerovia.getId() + " (" + aerovia.getDestino() + ").");
        }
        this.aerovia = aerovia;
        this.altitudePes = altitude.pes();
        this.entradaPrevista = entradaPrevista;
        this.aoChegar = aoChegar;
    }

    /** Associa o trecho ao plano, na posição indicada, e calcula a chegada. */
    void vincular(PlanoDeVoo plano, int ordem) {
        this.plano = plano;
        this.ordem = ordem;
        recalcularChegada();
    }

    /** Substitui os dados informados pelo usuário, mantendo a identidade e a posição do trecho. */
    void substituirPor(Trecho novo) {
        definir(novo.aerovia, novo.getAltitude(), novo.entradaPrevista, novo.aoChegar);
        recalcularChegada();
    }

    void renumerar(int novaOrdem) {
        this.ordem = novaOrdem;
    }

    /** Recalcula a chegada derivada (ex.: após troca da aeronave do plano). Não altera a entrada informada. */
    void recalcularChegada() {
        this.chegadaPrevista = entradaPrevista.plus(tempoDeVoo());
    }

    /** Duração do trecho = distância da aerovia / velocidade de cruzeiro da aeronave do plano. */
    public Duration tempoDeVoo() {
        return plano.getAeronave().tempoDeVoo(aerovia.getDistanciaKm());
    }

    /** Período de utilização da aerovia: [entrada, chegada). */
    public IntervaloDeTempo usoDaAerovia() {
        return new IntervaloDeTempo(entradaPrevista, chegadaPrevista);
    }

    /** Período em solo no destino da aerovia, se houver pouso. */
    public Optional<IntervaloDeTempo> periodoEmSolo() {
        if (aoChegar instanceof Pouso pouso) {
            return Optional.of(pouso.periodoEmSolo(chegadaPrevista));
        }
        return Optional.empty();
    }

    /** Horário em que a aeronave deve entrar na próxima aerovia: chegada (+ permanência, se houver pouso). */
    public LocalDateTime entradaEsperadaNaProxima() {
        return chegadaPrevista.plus(aoChegar.tempoEmSolo());
    }

    public Aeroporto origem() {
        return aerovia.getOrigem();
    }

    public Aeroporto destino() {
        return aerovia.getDestino();
    }

    public boolean terminaEmPouso() {
        return aoChegar instanceof Pouso;
    }

    public Long getId() {
        return id;
    }

    public PlanoDeVoo getPlano() {
        return plano;
    }

    public int getOrdem() {
        return ordem;
    }

    public Aerovia getAerovia() {
        return aerovia;
    }

    public Altitude getAltitude() {
        return Altitude.de(altitudePes);
    }

    public LocalDateTime getEntradaPrevista() {
        return entradaPrevista;
    }

    /** Chegada ao destino da aerovia, calculada pelo sistema. */
    public LocalDateTime getChegada() {
        return chegadaPrevista;
    }

    public PassagemAeroporto getAoChegar() {
        return aoChegar;
    }
}
