package br.com.planosdevoo.gestao.domain.model.validacao;

import br.com.planosdevoo.gestao.domain.model.frota.Aeronave;
import br.com.planosdevoo.gestao.domain.model.ocupacao.Conflito;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ControleDeOcupacao;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.planos.Pouso;
import br.com.planosdevoo.gestao.domain.model.planos.Trecho;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDaAerovia;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDoAeroporto;
import br.com.planosdevoo.gestao.domain.model.validacao.Violacao.Categoria;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.CadastroDaRede;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Serviço de domínio que valida um plano. Reúne todas as violações encontradas, em quatro grupos:
 * <ol>
 *   <li>rede: aerovias, aeroportos e vagas usados pelo plano existem no cadastro da rede;</li>
 *   <li>percurso e horários;</li>
 *   <li>aeronave (regras da categoria) e autonomia;</li>
 *   <li>disponibilidade de altitudes e vagas no momento da validação.</li>
 * </ol>
 * Se o cadastro da rede não puder ser consultado, a validação NÃO é concluída: a
 * {@code CadastroIndisponivelException} se propaga e nenhum plano é considerado válido
 * com dados que não puderam ser obtidos. Não altera o plano nem reserva recursos.
 */
public class ValidadorDePlano {

    public static final String AEROPORTO_INEXISTENTE = "AEROPORTO_INEXISTENTE";
    public static final String AEROVIA_INEXISTENTE = "AEROVIA_INEXISTENTE";
    public static final String AEROVIA_DIVERGENTE = "AEROVIA_DIVERGENTE";
    public static final String VAGA_INEXISTENTE = "VAGA_INEXISTENTE";
    public static final String SEM_TRECHOS = "SEM_TRECHOS";
    public static final String ORIGEM_INCOERENTE = "ORIGEM_INCOERENTE";
    public static final String DESTINO_INCOERENTE = "DESTINO_INCOERENTE";
    public static final String PERCURSO_DESCONTINUO = "PERCURSO_DESCONTINUO";
    public static final String POUSO_FINAL_OBRIGATORIO = "POUSO_FINAL_OBRIGATORIO";
    public static final String PARTIDA_NO_PASSADO = "PARTIDA_NO_PASSADO";
    public static final String ENTRADA_DIFERENTE_DA_PARTIDA = "ENTRADA_DIFERENTE_DA_PARTIDA";
    public static final String HORARIO_INCOMPATIVEL = "HORARIO_INCOMPATIVEL";
    public static final String LIMITE_DIARIO = "LIMITE_DIARIO";
    public static final String OPERACAO_NAO_PERMITIDA = "OPERACAO_NAO_PERMITIDA";
    public static final String AUTONOMIA_INSUFICIENTE = "AUTONOMIA_INSUFICIENTE";
    public static final String ALTITUDE_INDISPONIVEL = "ALTITUDE_INDISPONIVEL";
    public static final String VAGA_INDISPONIVEL = "VAGA_INDISPONIVEL";

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ControleDeOcupacao controleDeOcupacao;
    private final CadastroDaRede cadastroDaRede;

    public ValidadorDePlano(ControleDeOcupacao controleDeOcupacao, CadastroDaRede cadastroDaRede) {
        this.controleDeOcupacao = Objects.requireNonNull(controleDeOcupacao);
        this.cadastroDaRede = Objects.requireNonNull(cadastroDaRede);
    }

    public ResultadoValidacao validar(PlanoDeVoo plano, LocalDateTime agora) {
        List<Violacao> violacoes = new ArrayList<>();
        conferirRede(plano, violacoes);
        validarPercursoEHorarios(plano, agora, violacoes);
        validarAeronaveEAutonomia(plano, violacoes);
        verificarDisponibilidade(plano, violacoes);
        return new ResultadoValidacao(plano.getId(), violacoes, controleDeOcupacao.necessidadesDe(plano));
    }

    // ================================================================== 1. rede (dados obtidos do cadastro)

    void conferirRede(PlanoDeVoo plano, List<Violacao> violacoes) {
        Map<String, Optional<DadosDoAeroporto>> aeroportos = new HashMap<>();
        for (String codigo : List.of(plano.getOrigem(), plano.getDestino())) {
            if (aeroporto(codigo, aeroportos).isEmpty()) {
                violacoes.add(Violacao.doPlano(Categoria.REDE, AEROPORTO_INEXISTENTE,
                        "O aeroporto " + codigo + " não está cadastrado na rede aérea."));
            }
        }
        for (Trecho trecho : plano.getPercurso()) {
            DadosDaAerovia usada = trecho.getAerovia();
            Optional<DadosDaAerovia> cadastrada = cadastroDaRede.aerovia(usada.id());
            if (cadastrada.isEmpty()) {
                violacoes.add(Violacao.doTrecho(Categoria.REDE, AEROVIA_INEXISTENTE, trecho.getOrdem(),
                        "A aerovia " + usada.id() + " não está cadastrada na rede aérea."));
            } else if (!cadastrada.get().equals(usada)) {
                violacoes.add(Violacao.doTrecho(Categoria.REDE, AEROVIA_DIVERGENTE, trecho.getOrdem(),
                        "Os dados da aerovia " + usada.id() + " no plano (" + usada + ", " + usada.distanciaKm()
                                + " km) diferem do cadastro (" + cadastrada.get() + ", " + cadastrada.get().distanciaKm() + " km)."));
            }
            if (trecho.getAoChegar() instanceof Pouso pouso) {
                Optional<DadosDoAeroporto> aeroporto = aeroporto(pouso.vaga().aeroporto(), aeroportos);
                if (aeroporto.isPresent() && !aeroporto.get().possuiVaga(pouso.vaga().numero())) {
                    violacoes.add(Violacao.doTrecho(Categoria.REDE, VAGA_INEXISTENTE, trecho.getOrdem(),
                            "A vaga " + pouso.vaga() + " não está cadastrada no aeroporto " + pouso.vaga().aeroporto() + "."));
                }
            }
        }
    }

    private Optional<DadosDoAeroporto> aeroporto(String codigo, Map<String, Optional<DadosDoAeroporto>> cache) {
        return cache.computeIfAbsent(codigo, cadastroDaRede::aeroporto);
    }

    // ================================================================== 2. percurso e horários

    void validarPercursoEHorarios(PlanoDeVoo plano, LocalDateTime agora, List<Violacao> violacoes) {
        if (!plano.getPartidaPrevista().isAfter(agora)) {
            violacoes.add(Violacao.doPlano(Categoria.HORARIOS, PARTIDA_NO_PASSADO,
                    "A partida prevista (" + fmt(plano.getPartidaPrevista()) + ") não é futura em relação ao momento atual ("
                            + fmt(agora) + ")."));
        }
        List<Trecho> percurso = plano.getPercurso();
        if (percurso.isEmpty()) {
            violacoes.add(Violacao.doPlano(Categoria.PERCURSO, SEM_TRECHOS, "O plano não possui trechos."));
            return;
        }
        Trecho primeiro = percurso.get(0);
        Trecho ultimo = percurso.get(percurso.size() - 1);

        if (!primeiro.origem().equals(plano.getOrigem())) {
            violacoes.add(Violacao.doTrecho(Categoria.PERCURSO, ORIGEM_INCOERENTE, primeiro.getOrdem(),
                    "A primeira aerovia (" + primeiro.getAerovia() + ") parte de " + primeiro.origem()
                            + ", mas a origem do plano é " + plano.getOrigem() + "."));
        }
        if (!ultimo.destino().equals(plano.getDestino())) {
            violacoes.add(Violacao.doTrecho(Categoria.PERCURSO, DESTINO_INCOERENTE, ultimo.getOrdem(),
                    "A última aerovia (" + ultimo.getAerovia() + ") chega a " + ultimo.destino()
                            + ", mas o destino do plano é " + plano.getDestino() + "."));
        }
        for (int i = 1; i < percurso.size(); i++) {
            Trecho anterior = percurso.get(i - 1);
            Trecho atual = percurso.get(i);
            if (!anterior.destino().equals(atual.origem())) {
                violacoes.add(Violacao.doTrecho(Categoria.PERCURSO, PERCURSO_DESCONTINUO, atual.getOrdem(),
                        "Descontinuidade: a aerovia " + anterior.getAerovia().id() + " chega a " + anterior.destino()
                                + ", mas a aerovia seguinte " + atual.getAerovia().id() + " parte de " + atual.origem() + "."));
            }
        }
        if (!ultimo.terminaEmPouso()) {
            violacoes.add(Violacao.doTrecho(Categoria.PERCURSO, POUSO_FINAL_OBRIGATORIO, ultimo.getOrdem(),
                    "No destino final (" + ultimo.destino() + ") deve obrigatoriamente ocorrer pouso."));
        }
        if (!primeiro.getEntradaPrevista().equals(plano.getPartidaPrevista())) {
            violacoes.add(Violacao.doTrecho(Categoria.HORARIOS, ENTRADA_DIFERENTE_DA_PARTIDA, primeiro.getOrdem(),
                    "A entrada na primeira aerovia (" + fmt(primeiro.getEntradaPrevista())
                            + ") deve corresponder à partida do plano (" + fmt(plano.getPartidaPrevista()) + ")."));
        }
        for (int i = 1; i < percurso.size(); i++) {
            Trecho anterior = percurso.get(i - 1);
            Trecho atual = percurso.get(i);
            LocalDateTime esperada = anterior.entradaEsperadaNaProxima();
            if (!atual.getEntradaPrevista().equals(esperada)) {
                String explicacao = anterior.terminaEmPouso()
                        ? "chegada calculada " + fmt(anterior.getChegada()) + " + permanência de "
                          + anterior.getAoChegar().tempoEmSolo().toMinutes() + " min"
                        : "chegada calculada após sobrevoo";
                violacoes.add(Violacao.doTrecho(Categoria.HORARIOS, HORARIO_INCOMPATIVEL, atual.getOrdem(),
                        "Entrada informada " + fmt(atual.getEntradaPrevista()) + " incompatível com a duração calculada do trecho "
                                + anterior.getOrdem() + " (" + anterior.tempoDeVoo().toMinutes() + " min): esperado "
                                + fmt(esperada) + " (" + explicacao + ")."));
            }
        }
        LocalDateTime chegadaFinal = ultimo.getChegada();
        if (!chegadaFinal.toLocalDate().equals(plano.getPartidaPrevista().toLocalDate())) {
            violacoes.add(Violacao.doTrecho(Categoria.HORARIOS, LIMITE_DIARIO, ultimo.getOrdem(),
                    "O voo deve iniciar e terminar no mesmo dia: partida em " + plano.getPartidaPrevista().toLocalDate()
                            + ", chegada ao destino final em " + fmt(chegadaFinal) + "."));
        }
    }

    // ================================================================== 3. aeronave e autonomia

    void validarAeronaveEAutonomia(PlanoDeVoo plano, List<Violacao> violacoes) {
        Aeronave aeronave = plano.getAeronave();
        double limite = aeronave.limiteSemReabastecerKm();
        double acumulada = 0;
        boolean jaReportadoNestaPerna = false;
        for (Trecho trecho : plano.getPercurso()) {
            for (String problema : aeronave.verificarOperacao(trecho.getAltitude(), trecho.usoDaAerovia())) {
                violacoes.add(Violacao.doTrecho(Categoria.AERONAVE, OPERACAO_NAO_PERMITIDA, trecho.getOrdem(),
                        "Aeronave " + aeronave + ", aerovia " + trecho.getAerovia().id() + ": " + problema));
            }
            acumulada += trecho.getAerovia().distanciaKm();
            if (acumulada > limite && !jaReportadoNestaPerna) {
                violacoes.add(Violacao.doTrecho(Categoria.AUTONOMIA, AUTONOMIA_INSUFICIENTE, trecho.getOrdem(),
                        "Distância desde o último abastecimento chega a " + num(acumulada) + " km no trecho "
                                + trecho.getOrdem() + ", acima do limite de " + num(limite) + " km (85% da autonomia de "
                                + num(aeronave.getAutonomiaKm()) + " km). Sobrevoos não reabastecem; considere um pouso."));
                jaReportadoNestaPerna = true;
            }
            if (trecho.getAoChegar().reabastece()) {
                acumulada = 0;
                jaReportadoNestaPerna = false;
            }
        }
    }

    // ================================================================== 4. disponibilidade

    void verificarDisponibilidade(PlanoDeVoo plano, List<Violacao> violacoes) {
        for (Conflito conflito : controleDeOcupacao.conflitos(plano)) {
            String codigo = conflito.tipo() == Conflito.TipoRecurso.ALTITUDE ? ALTITUDE_INDISPONIVEL : VAGA_INDISPONIVEL;
            violacoes.add(Violacao.doTrecho(Categoria.DISPONIBILIDADE, codigo, conflito.trecho(), conflito.mensagem()));
        }
    }

    private static String fmt(LocalDateTime instante) {
        return FORMATO.format(instante);
    }

    private static String num(double valor) {
        return BigDecimal.valueOf(valor).stripTrailingZeros().toPlainString();
    }
}
