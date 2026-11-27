package br.com.planosdevoo.gestao.domain.model.ocupacao;

import br.com.planosdevoo.gestao.domain.model.rede.DadosDaAerovia;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDoAeroporto;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** Panorama das reservas de um dia, por aerovia e por aeroporto (consequência dos planos aprovados). */
public record OcupacaoDoDia(LocalDate data, List<OcupacaoDaAerovia> aerovias, List<OcupacaoDoAeroporto> aeroportos) {

    public record OcupacaoDaAerovia(DadosDaAerovia aerovia, List<ReservaAerovia> reservas) {
    }

    public record OcupacaoDoAeroporto(DadosDoAeroporto aeroporto, List<ReservaVaga> reservas) {
    }

    public static OcupacaoDoDia montar(LocalDate data, List<DadosDaAerovia> aerovias, List<DadosDoAeroporto> aeroportos,
                                       List<Reserva> reservasDoDia) {
        List<OcupacaoDaAerovia> porAerovia = aerovias.stream()
                .map(av -> new OcupacaoDaAerovia(av, reservasDoDia.stream()
                        .filter(r -> r instanceof ReservaAerovia ra && ra.aeroviaId().equals(av.id()))
                        .map(r -> (ReservaAerovia) r)
                        .sorted(Comparator.comparing((ReservaAerovia r) -> r.slot().inicio())
                                .thenComparing(r -> r.altitude().pes()))
                        .toList()))
                .toList();
        List<OcupacaoDoAeroporto> porAeroporto = aeroportos.stream()
                .map(ap -> new OcupacaoDoAeroporto(ap, reservasDoDia.stream()
                        .filter(r -> r instanceof ReservaVaga rv && rv.vaga().aeroporto().equals(ap.codigo()))
                        .map(r -> (ReservaVaga) r)
                        .sorted(Comparator.comparing((ReservaVaga r) -> r.slot().inicio())
                                .thenComparing(r -> r.vaga().numero()))
                        .toList()))
                .toList();
        return new OcupacaoDoDia(data, porAerovia, porAeroporto);
    }

    public int totalDeAerovias() {
        return aerovias.size();
    }

    public int aeroviasComOcupacao() {
        return (int) aerovias.stream().filter(a -> !a.reservas().isEmpty()).count();
    }
}
