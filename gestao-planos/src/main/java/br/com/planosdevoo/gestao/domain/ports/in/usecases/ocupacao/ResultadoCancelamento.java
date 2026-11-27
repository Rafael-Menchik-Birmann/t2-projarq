package br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao;

import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;

public record ResultadoCancelamento(PlanoDeVoo plano, int reservasLiberadas) {
}
