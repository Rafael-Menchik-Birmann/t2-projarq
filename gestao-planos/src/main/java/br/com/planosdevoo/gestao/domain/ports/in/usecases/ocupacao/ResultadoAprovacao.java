package br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao;

import br.com.planosdevoo.gestao.domain.model.ocupacao.NecessidadesDeRecursos;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;

public record ResultadoAprovacao(PlanoDeVoo plano, int reservasEfetivadas, NecessidadesDeRecursos recursosReservados) {
}
