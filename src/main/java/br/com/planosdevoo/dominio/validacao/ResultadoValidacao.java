package br.com.planosdevoo.dominio.validacao;

import br.com.planosdevoo.dominio.ocupacao.NecessidadesDeRecursos;

import java.util.List;

/**
 * Resultado da validação de um plano: todas as violações encontradas (a validação não
 * para na primeira falha) e os recursos que o plano precisaria reservar.
 */
public record ResultadoValidacao(Long planoId, List<Violacao> violacoes, NecessidadesDeRecursos recursosNecessarios) {

    public ResultadoValidacao {
        violacoes = List.copyOf(violacoes);
    }

    public boolean valido() {
        return violacoes.isEmpty();
    }

    public boolean violou(String codigo) {
        return violacoes.stream().anyMatch(v -> v.codigo().equals(codigo));
    }
}
