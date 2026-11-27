package br.com.planosdevoo.gestao.domain.model.ocupacao;

import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.rede.VagaRef;
import br.com.planosdevoo.gestao.domain.model.tempo.SlotHorario;

import java.util.List;

/**
 * Recursos de que um plano precisa: para cada trecho, a altitude na aerovia durante os slots de
 * uso; para cada pouso, a vaga durante os slots de permanência.
 */
public record NecessidadesDeRecursos(List<UsoDeAltitude> altitudes, List<UsoDeVaga> vagas) {

    public NecessidadesDeRecursos {
        altitudes = List.copyOf(altitudes);
        vagas = List.copyOf(vagas);
    }

    public record UsoDeAltitude(int trecho, String aeroviaId, Altitude altitude, List<SlotHorario> slots) {
        public UsoDeAltitude {
            slots = List.copyOf(slots);
        }
    }

    public record UsoDeVaga(int trecho, VagaRef vaga, List<SlotHorario> slots) {
        public UsoDeVaga {
            slots = List.copyOf(slots);
        }
    }
}
