package br.com.planosdevoo.gestao.infra.adapters.out.persistence.mapper;

import br.com.planosdevoo.gestao.domain.model.ocupacao.Reserva;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ReservaAerovia;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ReservaVaga;
import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.rede.VagaRef;
import br.com.planosdevoo.gestao.domain.model.tempo.SlotHorario;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity.ReservaJpaEntity;

public final class ReservaMapper {

    private ReservaMapper() {
    }

    public static Reserva paraDominio(ReservaJpaEntity e) {
        return ReservaJpaEntity.AEROVIA.equals(e.getTipo()) ? aerovia(e) : vaga(e);
    }

    public static ReservaAerovia aerovia(ReservaJpaEntity e) {
        return new ReservaAerovia(e.getPlanoId(), new SlotHorario(e.getSlotInicio()), e.getAeroviaId(), Altitude.de(e.getAltitudePes()));
    }

    public static ReservaVaga vaga(ReservaJpaEntity e) {
        return new ReservaVaga(e.getPlanoId(), new SlotHorario(e.getSlotInicio()), new VagaRef(e.getVagaAeroporto(), e.getVagaNumero()));
    }

    public static ReservaJpaEntity paraEntidade(Reserva r) {
        return switch (r) {
            case ReservaAerovia a -> ReservaJpaEntity.deAerovia(a.planoId(), a.slot().inicio(), a.aeroviaId(), a.altitude().pes());
            case ReservaVaga v -> ReservaJpaEntity.deVaga(v.planoId(), v.slot().inicio(), v.vaga().aeroporto(), v.vaga().numero());
        };
    }
}
