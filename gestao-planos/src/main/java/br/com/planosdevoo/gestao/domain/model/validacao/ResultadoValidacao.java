package br.com.planosdevoo.gestao.domain.model.validacao;

import br.com.planosdevoo.gestao.domain.model.ocupacao.NecessidadesDeRecursos;

import java.util.List;

/** Resultado da validação: todas as violações encontradas e os recursos que o plano precisaria reservar. */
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
