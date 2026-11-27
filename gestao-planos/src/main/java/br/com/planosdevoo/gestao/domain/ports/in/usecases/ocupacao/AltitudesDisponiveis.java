package br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao;

import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDaAerovia;
import br.com.planosdevoo.gestao.domain.model.tempo.IntervaloDeTempo;

import java.util.List;

public record AltitudesDisponiveis(DadosDaAerovia aerovia, IntervaloDeTempo periodo, List<Altitude> livres,
                                   List<Altitude> ocupadas) {
}
