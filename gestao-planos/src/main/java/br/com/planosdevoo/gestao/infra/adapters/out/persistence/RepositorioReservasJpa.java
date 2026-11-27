package br.com.planosdevoo.gestao.infra.adapters.out.persistence;

import br.com.planosdevoo.gestao.domain.model.comum.ConflitoDeReservaException;
import br.com.planosdevoo.gestao.domain.model.ocupacao.Reserva;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ReservaAerovia;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ReservaVaga;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioReservas;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity.ReservaJpaEntity;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.mapper.ReservaMapper;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.springdata.ReservaSpringDataRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * Adaptador de saída: reservas. Traduz a violação dos índices únicos (outro plano reservou o mesmo
 * recurso no mesmo slot) para a exceção de domínio {@link ConflitoDeReservaException}.
 */
@Component
public class RepositorioReservasJpa implements RepositorioReservas {

    private final ReservaSpringDataRepository reservas;

    public RepositorioReservasJpa(ReservaSpringDataRepository reservas) {
        this.reservas = reservas;
    }

    @Override
    public List<ReservaAerovia> reservasDaAerovia(String aeroviaId, Collection<LocalDateTime> slots) {
        return reservas.findByTipoAndAeroviaIdAndSlotInicioIn(ReservaJpaEntity.AEROVIA, aeroviaId, slots).stream()
                .map(ReservaMapper::aerovia).toList();
    }

    @Override
    public List<ReservaVaga> reservasDeVagasDoAeroporto(String codigoAeroporto, Collection<LocalDateTime> slots) {
        return reservas.findByTipoAndVagaAeroportoAndSlotInicioIn(ReservaJpaEntity.VAGA, codigoAeroporto, slots).stream()
                .map(ReservaMapper::vaga).toList();
    }

    @Override
    public List<Reserva> reservasEntre(LocalDateTime inicio, LocalDateTime fim) {
        return reservas.comSlotEntre(inicio, fim).stream().map(ReservaMapper::paraDominio).toList();
    }

    @Override
    public List<Reserva> reservasDoPlano(Long planoId) {
        return reservas.findByPlanoIdOrderBySlotInicioAscIdAsc(planoId).stream().map(ReservaMapper::paraDominio).toList();
    }

    @Override
    public void salvarTodas(List<? extends Reserva> novas) {
        try {
            reservas.saveAllAndFlush(novas.stream().map(ReservaMapper::paraEntidade).toList());
        } catch (DataIntegrityViolationException e) {
            throw new ConflitoDeReservaException("Um recurso necessário ao plano foi reservado por outro plano durante a "
                    + "aprovação. Nenhuma reserva foi efetivada; o plano continua EM_EDICAO. Valide novamente.");
        }
    }

    @Override
    public int removerDoPlano(Long planoId) {
        return reservas.removerDoPlano(planoId);
    }
}
