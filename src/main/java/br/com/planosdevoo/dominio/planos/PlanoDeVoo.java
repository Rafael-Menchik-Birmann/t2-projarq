package br.com.planosdevoo.dominio.planos;

import br.com.planosdevoo.dominio.comum.OperacaoNaoPermitidaException;
import br.com.planosdevoo.dominio.comum.RegraDeNegocioException;
import br.com.planosdevoo.dominio.frota.Aeronave;
import br.com.planosdevoo.dominio.frota.Piloto;
import br.com.planosdevoo.dominio.rede.Aeroporto;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Plano de voo — raiz do agregado que contém o percurso (sequência ordenada de trechos).
 * <p>
 * Encapsula o ciclo de vida: somente planos EM_EDICAO podem ser modificados; depois de
 * aprovado, abandonado ou cancelado o plano preserva as informações que possuía.
 * A validação completa (percurso, horários, aeronave, autonomia e disponibilidade) é
 * responsabilidade do serviço de domínio {@code ValidadorDePlano}, pois depende do
 * estado de ocupação dos recursos, externo ao agregado.
 */
@Entity
@Table(name = "plano_de_voo")
public class PlanoDeVoo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "piloto_id", nullable = false)
    private Piloto piloto;

    @ManyToOne(optional = false)
    @JoinColumn(name = "aeronave_prefixo", nullable = false)
    private Aeronave aeronave;

    @ManyToOne(optional = false)
    @JoinColumn(name = "origem_codigo", nullable = false)
    private Aeroporto origem;

    @ManyToOne(optional = false)
    @JoinColumn(name = "destino_codigo", nullable = false)
    private Aeroporto destino;

    @Column(name = "partida_prevista", nullable = false)
    private LocalDateTime partidaPrevista;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao", nullable = false, length = 20)
    private SituacaoPlano situacao;

    @OneToMany(mappedBy = "plano", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem")
    private List<Trecho> percurso = new ArrayList<>();

    @Version
    @Column(name = "versao", nullable = false)
    private long versao;

    protected PlanoDeVoo() {
        // JPA
    }

    public PlanoDeVoo(Piloto piloto, Aeronave aeronave, Aeroporto origem, Aeroporto destino, LocalDateTime partidaPrevista) {
        definirDados(piloto, aeronave, origem, destino, partidaPrevista);
        this.situacao = SituacaoPlano.EM_EDICAO;
    }

    // ------------------------------------------------------------------ edição

    public void alterarDados(Piloto piloto, Aeronave aeronave, Aeroporto origem, Aeroporto destino, LocalDateTime partidaPrevista) {
        exigirEmEdicao("alterar os dados do plano");
        definirDados(piloto, aeronave, origem, destino, partidaPrevista);
        // a troca de aeronave muda a velocidade e, portanto, as chegadas calculadas;
        // os horários de entrada informados pelo usuário NÃO são alterados.
        percurso.forEach(Trecho::recalcularChegada);
    }

    public void incluirTrecho(Trecho trecho) {
        exigirEmEdicao("incluir trechos");
        Objects.requireNonNull(trecho);
        percurso.add(trecho);
        trecho.vincular(this, percurso.size());
    }

    public void alterarTrecho(int ordem, Trecho novosDados) {
        exigirEmEdicao("alterar trechos");
        trecho(ordem).substituirPor(novosDados);
    }

    public void removerTrecho(int ordem) {
        exigirEmEdicao("remover trechos");
        percurso.remove(trecho(ordem));
        for (int i = 0; i < percurso.size(); i++) {
            percurso.get(i).renumerar(i + 1);
        }
    }

    public Trecho trecho(int ordem) {
        if (ordem < 1 || ordem > percurso.size()) {
            throw new RegraDeNegocioException("O plano " + id + " não possui o trecho " + ordem
                    + " (possui " + percurso.size() + " trecho(s)).");
        }
        return percurso.get(ordem - 1);
    }

    // ------------------------------------------------------------------ ciclo de vida

    /** Marca o plano como aprovado. As verificações e reservas são feitas pelo serviço de aprovação. */
    public void aprovar() {
        exigirEmEdicao("aprovar");
        this.situacao = SituacaoPlano.APROVADO;
    }

    public void abandonar() {
        exigirEmEdicao("abandonar");
        this.situacao = SituacaoPlano.ABANDONADO;
    }

    /** Cancela um plano aprovado cuja partida ainda não ocorreu. */
    public void cancelar(LocalDateTime agora) {
        if (situacao != SituacaoPlano.APROVADO) {
            throw new OperacaoNaoPermitidaException("Somente planos aprovados podem ser cancelados; o plano "
                    + id + " está " + situacao + ".");
        }
        if (foiExecutado(agora)) {
            throw new OperacaoNaoPermitidaException("O plano " + id + " não pode ser cancelado: a partida prevista ("
                    + partidaPrevista + ") já ocorreu e o voo é considerado executado.");
        }
        this.situacao = SituacaoPlano.CANCELADO;
    }

    /** Um plano aprovado cuja partida já passou corresponde a um voo executado. */
    public boolean foiExecutado(LocalDateTime agora) {
        return situacao == SituacaoPlano.APROVADO && !partidaPrevista.isAfter(agora);
    }

    public boolean estaEmEdicao() {
        return situacao == SituacaoPlano.EM_EDICAO;
    }

    public void exigirEmEdicao(String operacao) {
        if (!estaEmEdicao()) {
            throw new OperacaoNaoPermitidaException("Não é possível " + operacao + ": o plano " + id + " está "
                    + situacao + " e somente planos EM_EDICAO podem ser modificados, validados ou aprovados.");
        }
    }

    // ------------------------------------------------------------------ consultas

    /** Chegada ao destino final (chegada do último trecho), se o percurso não estiver vazio. */
    public Optional<LocalDateTime> chegadaAoDestino() {
        return percurso.isEmpty() ? Optional.empty() : Optional.of(percurso.get(percurso.size() - 1).getChegada());
    }

    private void definirDados(Piloto piloto, Aeronave aeronave, Aeroporto origem, Aeroporto destino, LocalDateTime partidaPrevista) {
        this.piloto = Objects.requireNonNull(piloto, "o piloto é obrigatório");
        this.aeronave = Objects.requireNonNull(aeronave, "a aeronave é obrigatória");
        this.origem = Objects.requireNonNull(origem, "o aeroporto de origem é obrigatório");
        this.destino = Objects.requireNonNull(destino, "o aeroporto de destino é obrigatório");
        Objects.requireNonNull(partidaPrevista, "a data e hora previstas de partida são obrigatórias");
        if (origem.equals(destino)) {
            throw new RegraDeNegocioException("Origem e destino do plano devem ser aeroportos diferentes.");
        }
        if (!partidaPrevista.equals(partidaPrevista.truncatedTo(ChronoUnit.MINUTES))) {
            throw new RegraDeNegocioException("Os horários do plano são expressos em minutos inteiros (sem segundos).");
        }
        this.partidaPrevista = partidaPrevista;
    }

    public Long getId() {
        return id;
    }

    public Piloto getPiloto() {
        return piloto;
    }

    public Aeronave getAeronave() {
        return aeronave;
    }

    public Aeroporto getOrigem() {
        return origem;
    }

    public Aeroporto getDestino() {
        return destino;
    }

    public LocalDateTime getPartidaPrevista() {
        return partidaPrevista;
    }

    public SituacaoPlano getSituacao() {
        return situacao;
    }

    public List<Trecho> getPercurso() {
        return Collections.unmodifiableList(percurso);
    }

    public long getVersao() {
        return versao;
    }
}
