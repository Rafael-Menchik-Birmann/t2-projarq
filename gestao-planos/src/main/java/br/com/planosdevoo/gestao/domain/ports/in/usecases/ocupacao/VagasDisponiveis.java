package br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao;

import br.com.planosdevoo.gestao.domain.model.rede.DadosDoAeroporto;
import br.com.planosdevoo.gestao.domain.model.tempo.IntervaloDeTempo;

import java.util.List;

public record VagasDisponiveis(DadosDoAeroporto aeroporto, IntervaloDeTempo periodo, List<Integer> livres,
                               List<Integer> ocupadas) {
}
