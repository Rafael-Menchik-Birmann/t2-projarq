package br.com.planosdevoo.dominio.validacao;

import br.com.planosdevoo.dominio.frota.Aeronave;
import br.com.planosdevoo.dominio.ocupacao.Conflito;
import br.com.planosdevoo.dominio.ocupacao.ControleDeOcupacao;
import br.com.planosdevoo.dominio.planos.PlanoDeVoo;
import br.com.planosdevoo.dominio.planos.Trecho;
import br.com.planosdevoo.dominio.validacao.Violacao.Categoria;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Serviço de domínio que valida um plano de voo. Reúne todas as violações encontradas
 * (não para na primeira), organizadas em três grupos — os mesmos «include» do caso de uso
 * "Validar plano":
 * <ol>
 *   <li>percurso e horários;</li>
 *   <li>aeronave (regras de operação da categoria) e autonomia;</li>
 *   <li>disponibilidade de altitudes e vagas no momento da validação.</li>
 * </ol>
 * Não altera o plano nem reserva recursos.
 */
public class ValidadorDePlano {

    // códigos estáveis das regras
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

    public ValidadorDePlano(ControleDeOcupacao controleDeOcupacao) {
        this.controleDeOcupacao = Objects.requireNonNull(controleDeOcupacao);
    }

    /**
     * Valida o plano no instante {@code agora} (usado para exigir partida futura e para
     * considerar a ocupação vigente).
     */
    public ResultadoValidacao validar(PlanoDeVoo plano, LocalDateTime agora) {
        List<Violacao> violacoes = new ArrayList<>();
        validarPercursoEHorarios(plano, agora, violacoes);
        validarAeronaveEAutonomia(plano, violacoes);
        verificarDisponibilidade(plano, violacoes);
        return new ResultadoValidacao(plano.getId(), violacoes, controleDeOcupacao.necessidadesDe(plano));
    }

    // ================================================================== 1. percurso e horários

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
                        "Descontinuidade: a aerovia " + anterior.getAerovia().getId() + " chega a " + anterior.destino()
                                + ", mas a aerovia seguinte " + atual.getAerovia().getId() + " parte de " + atual.origem() + "."));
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

    // ================================================================== 2. aeronave e autonomia

    void validarAeronaveEAutonomia(PlanoDeVoo plano, List<Violacao> violacoes) {
        Aeronave aeronave = plano.getAeronave();
        double limite = aeronave.limiteSemReabastecerKm();
        double acumulada = 0;
        boolean jaReportadoNestaPerna = false;

        for (Trecho trecho : plano.getPercurso()) {
            for (String problema : aeronave.verificarOperacao(trecho.getAltitude(), trecho.usoDaAerovia())) {
                violacoes.add(Violacao.doTrecho(Categoria.AERONAVE, OPERACAO_NAO_PERMITIDA, trecho.getOrdem(),
                        "Aeronave " + aeronave + ", aerovia " + trecho.getAerovia().getId() + ": " + problema));
            }

            acumulada += trecho.getAerovia().getDistanciaKm();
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

    // ================================================================== 3. disponibilidade

    void verificarDisponibilidade(PlanoDeVoo plano, List<Violacao> violacoes) {
        for (Conflito conflito : controleDeOcupacao.conflitos(plano)) {
            String codigo = conflito.tipo() == Conflito.TipoRecurso.ALTITUDE ? ALTITUDE_INDISPONIVEL : VAGA_INDISPONIVEL;
            violacoes.add(Violacao.doTrecho(Categoria.DISPONIBILIDADE, codigo, conflito.trecho(), conflito.mensagem()));
        }
    }

    // ================================================================== auxiliares

    private static String fmt(LocalDateTime instante) {
        return FORMATO.format(instante);
    }

    private static String num(double valor) {
        return BigDecimal.valueOf(valor).stripTrailingZeros().toPlainString();
    }
}
