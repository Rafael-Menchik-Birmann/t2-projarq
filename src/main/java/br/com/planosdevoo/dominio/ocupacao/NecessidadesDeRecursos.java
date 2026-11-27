package br.com.planosdevoo.dominio.ocupacao;

import br.com.planosdevoo.dominio.rede.Aerovia;
import br.com.planosdevoo.dominio.rede.Altitude;
import br.com.planosdevoo.dominio.rede.Vaga;
import br.com.planosdevoo.dominio.tempo.SlotHorario;

import java.util.List;

/**
 * Recursos de que um plano precisa: para cada trecho, a altitude na aerovia durante os
 * slots de uso; para cada pouso, a vaga durante os slots de permanência.
 */
public record NecessidadesDeRecursos(List<UsoDeAltitude> altitudes, List<UsoDeVaga> vagas) {

    public NecessidadesDeRecursos {
        altitudes = List.copyOf(altitudes);
        vagas = List.copyOf(vagas);
    }

    public record UsoDeAltitude(int trecho, Aerovia aerovia, Altitude altitude, List<SlotHorario> slots) {
        public UsoDeAltitude {
            slots = List.copyOf(slots);
        }
    }

    public record UsoDeVaga(int trecho, Vaga vaga, List<SlotHorario> slots) {
        public UsoDeVaga {
            slots = List.copyOf(slots);
        }
    }
}
