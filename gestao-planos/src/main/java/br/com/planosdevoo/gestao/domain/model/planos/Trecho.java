package br.com.planosdevoo.gestao.domain.model.planos;

import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;
import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDaAerovia;
import br.com.planosdevoo.gestao.domain.model.tempo.IntervaloDeTempo;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Optional;

/**
 * Trecho do percurso (entidade interna do agregado PlanoDeVoo): aerovia, altitude, horário
 * previsto de entrada e o que ocorre ao chegar. A chegada é DERIVADA pelo sistema:
 * chegada = entrada + distância / velocidade de cruzeiro da aeronave do plano.
 * <p>
 * Guarda uma cópia dos dados da aerovia ({@link DadosDaAerovia}) obtidos do cadastro da rede:
 * o plano não depende do cadastro para ser lido, e as aerovias são imutáveis no cadastro.
 */
public class Trecho {

    private PlanoDeVoo plano;
    private int ordem;
    private DadosDaAerovia aerovia;
    private Altitude altitude;
    private LocalDateTime entradaPrevista;
    private LocalDateTime chegada;
    private PassagemAeroporto aoChegar;

    public Trecho(DadosDaAerovia aerovia, Altitude altitude, LocalDateTime entradaPrevista, PassagemAeroporto aoChegar) {
        definir(aerovia, altitude, entradaPrevista, aoChegar);
    }

    private void definir(DadosDaAerovia aerovia, Altitude altitude, LocalDateTime entradaPrevista, PassagemAeroporto aoChegar) {
        Objects.requireNonNull(aerovia, "a aerovia é obrigatória");
        Objects.requireNonNull(altitude, "a altitude é obrigatória");
        Objects.requireNonNull(entradaPrevista, "o horário previsto de entrada é obrigatório");
        Objects.requireNonNull(aoChegar, "é obrigatório informar o que ocorre ao chegar (SOBREVOO ou POUSO)");
        if (!entradaPrevista.equals(entradaPrevista.truncatedTo(ChronoUnit.MINUTES))) {
            throw new RegraDeNegocioException("Os horários do plano são expressos em minutos inteiros (sem segundos).");
        }
        if (aoChegar instanceof Pouso pouso && !pouso.vaga().aeroporto().equals(aerovia.destino())) {
            throw new RegraDeNegocioException("A vaga " + pouso.vaga() + " não pertence ao aeroporto de destino da aerovia "
                    + aerovia.id() + " (" + aerovia.destino() + ").");
        }
        this.aerovia = aerovia;
        this.altitude = altitude;
        this.entradaPrevista = entradaPrevista;
        this.aoChegar = aoChegar;
    }

    void vincular(PlanoDeVoo plano, int ordem) {
        this.plano = plano;
        this.ordem = ordem;
        recalcularChegada();
    }

    void substituirPor(Trecho novo) {
        definir(novo.aerovia, novo.altitude, novo.entradaPrevista, novo.aoChegar);
        recalcularChegada();
    }

    void renumerar(int novaOrdem) {
        this.ordem = novaOrdem;
    }

    void recalcularChegada() {
        this.chegada = entradaPrevista.plus(tempoDeVoo());
    }

    /** Duração = distância da aerovia / velocidade de cruzeiro da aeronave do plano. */
    public Duration tempoDeVoo() {
        return plano.getAeronave().tempoDeVoo(aerovia.distanciaKm());
    }

    /** Período de utilização da aerovia: [entrada, chegada). */
    public IntervaloDeTempo usoDaAerovia() {
        return new IntervaloDeTempo(entradaPrevista, chegada);
    }

    public Optional<IntervaloDeTempo> periodoEmSolo() {
        if (aoChegar instanceof Pouso pouso) {
            return Optional.of(pouso.periodoEmSolo(chegada));
        }
        return Optional.empty();
    }

    /** Horário em que a aeronave deve entrar na próxima aerovia: chegada (+ permanência, se houver pouso). */
    public LocalDateTime entradaEsperadaNaProxima() {
        return chegada.plus(aoChegar.tempoEmSolo());
    }

    public String origem() {
        return aerovia.origem();
    }

    public String destino() {
        return aerovia.destino();
    }

    public boolean terminaEmPouso() {
        return aoChegar instanceof Pouso;
    }

    public int getOrdem() {
        return ordem;
    }

    public DadosDaAerovia getAerovia() {
        return aerovia;
    }

    public Altitude getAltitude() {
        return altitude;
    }

    public LocalDateTime getEntradaPrevista() {
        return entradaPrevista;
    }

    public LocalDateTime getChegada() {
        return chegada;
    }

    public PassagemAeroporto getAoChegar() {
        return aoChegar;
    }
}
