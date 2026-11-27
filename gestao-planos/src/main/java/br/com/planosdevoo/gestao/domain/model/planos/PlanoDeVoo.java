package br.com.planosdevoo.gestao.domain.model.planos;

import br.com.planosdevoo.gestao.domain.model.comum.AcessoNegadoException;
import br.com.planosdevoo.gestao.domain.model.comum.OperacaoNaoPermitidaException;
import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;
import br.com.planosdevoo.gestao.domain.model.frota.Aeronave;
import br.com.planosdevoo.gestao.domain.model.frota.Piloto;

import java.time.Instant;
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
 * Encapsula o ciclo de vida e a propriedade: somente planos EM_EDICAO podem ser modificados,
 * e somente o criador do plano pode modificá-lo, validá-lo, aprová-lo, abandoná-lo ou cancelá-lo.
 * Origem e destino são códigos de aeroportos do cadastro da rede (a gestão não é dona do cadastro).
 */
public class PlanoDeVoo {

    private Long id;
    private String criador;
    private Piloto piloto;
    private Aeronave aeronave;
    private String origem;
    private String destino;
    private LocalDateTime partidaPrevista;
    private SituacaoPlano situacao;
    private Instant aprovadoEm;
    private final List<Trecho> percurso = new ArrayList<>();

    /** Novo plano: nasce EM_EDICAO, sem trechos, pertencente ao usuário que o criou. */
    public PlanoDeVoo(String criador, Piloto piloto, Aeronave aeronave, String origem, String destino,
                      LocalDateTime partidaPrevista) {
        if (criador == null || criador.isBlank()) {
            throw new RegraDeNegocioException("O criador do plano é obrigatório.");
        }
        this.criador = criador;
        definirDados(piloto, aeronave, origem, destino, partidaPrevista);
        this.situacao = SituacaoPlano.EM_EDICAO;
    }

    private PlanoDeVoo() {
    }

    /** Reconstitui um plano já persistido, preservando sua situação e seu percurso. */
    public static PlanoDeVoo reconstituir(Long id, String criador, Piloto piloto, Aeronave aeronave, String origem,
                                          String destino, LocalDateTime partidaPrevista, SituacaoPlano situacao,
                                          Instant aprovadoEm, List<Trecho> percurso) {
        PlanoDeVoo plano = new PlanoDeVoo();
        plano.id = Objects.requireNonNull(id, "id");
        plano.criador = Objects.requireNonNull(criador, "criador");
        plano.piloto = Objects.requireNonNull(piloto, "piloto");
        plano.aeronave = Objects.requireNonNull(aeronave, "aeronave");
        plano.origem = Objects.requireNonNull(origem, "origem");
        plano.destino = Objects.requireNonNull(destino, "destino");
        plano.partidaPrevista = Objects.requireNonNull(partidaPrevista, "partida");
        plano.situacao = Objects.requireNonNull(situacao, "situação");
        plano.aprovadoEm = aprovadoEm;
        for (Trecho trecho : percurso) {
            plano.percurso.add(trecho);
            trecho.vincular(plano, plano.percurso.size());
        }
        return plano;
    }

    // ------------------------------------------------------------------ propriedade

    public boolean pertenceA(String usuario) {
        return criador.equals(usuario);
    }

    /** Somente o criador opera sobre o plano; os demais usuários apenas o consultam. */
    public void exigirCriador(String usuario) {
        if (!pertenceA(usuario)) {
            throw new AcessoNegadoException("O plano " + id + " pertence a " + criador
                    + "; somente o criador pode alterá-lo, validá-lo, aprová-lo, abandoná-lo ou cancelá-lo.");
        }
    }

    // ------------------------------------------------------------------ edição

    public void alterarDados(Piloto piloto, Aeronave aeronave, String origem, String destino, LocalDateTime partidaPrevista) {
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

    /** Marca o plano como aprovado. Verificações e reservas são feitas pelo caso de uso de aprovação. */
    public void aprovar(Instant instante) {
        exigirEmEdicao("aprovar");
        this.situacao = SituacaoPlano.APROVADO;
        this.aprovadoEm = Objects.requireNonNull(instante);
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

    public Optional<LocalDateTime> chegadaAoDestino() {
        return percurso.isEmpty() ? Optional.empty() : Optional.of(percurso.get(percurso.size() - 1).getChegada());
    }

    private void definirDados(Piloto piloto, Aeronave aeronave, String origem, String destino, LocalDateTime partidaPrevista) {
        this.piloto = Objects.requireNonNull(piloto, "o piloto é obrigatório");
        this.aeronave = Objects.requireNonNull(aeronave, "a aeronave é obrigatória");
        Objects.requireNonNull(origem, "o aeroporto de origem é obrigatório");
        Objects.requireNonNull(destino, "o aeroporto de destino é obrigatório");
        Objects.requireNonNull(partidaPrevista, "a data e hora previstas de partida são obrigatórias");
        if (origem.equals(destino)) {
            throw new RegraDeNegocioException("Origem e destino do plano devem ser aeroportos diferentes.");
        }
        if (!partidaPrevista.equals(partidaPrevista.truncatedTo(ChronoUnit.MINUTES))) {
            throw new RegraDeNegocioException("Os horários do plano são expressos em minutos inteiros (sem segundos).");
        }
        this.origem = origem;
        this.destino = destino;
        this.partidaPrevista = partidaPrevista;
    }

    public Long getId() {
        return id;
    }

    public String getCriador() {
        return criador;
    }

    public Piloto getPiloto() {
        return piloto;
    }

    public Aeronave getAeronave() {
        return aeronave;
    }

    public String getOrigem() {
        return origem;
    }

    public String getDestino() {
        return destino;
    }

    public LocalDateTime getPartidaPrevista() {
        return partidaPrevista;
    }

    public SituacaoPlano getSituacao() {
        return situacao;
    }

    public Instant getAprovadoEm() {
        return aprovadoEm;
    }

    public List<Trecho> getPercurso() {
        return Collections.unmodifiableList(percurso);
    }
}
