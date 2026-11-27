package br.com.planosdevoo.persistencia;

import br.com.planosdevoo.dominio.ocupacao.RepositorioReservas;
import br.com.planosdevoo.dominio.ocupacao.Reserva;
import br.com.planosdevoo.dominio.ocupacao.ReservaAerovia;
import br.com.planosdevoo.dominio.ocupacao.ReservaVaga;
import br.com.planosdevoo.persistencia.jpa.ReservaJpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/** Adaptador Spring Data JPA da porta {@link RepositorioReservas}. */
@Repository
public class RepositorioReservasJpa implements RepositorioReservas {

    private final ReservaJpaRepository reservas;

    public RepositorioReservasJpa(ReservaJpaRepository reservas) {
        this.reservas = reservas;
    }

    @Override
    public List<ReservaAerovia> reservasDaAerovia(String aeroviaId, Collection<LocalDateTime> iniciosDosSlots) {
        return reservas.daAeroviaNosSlots(aeroviaId, iniciosDosSlots);
    }

    @Override
    public List<ReservaVaga> reservasDeVagasDoAeroporto(String codigoAeroporto, Collection<LocalDateTime> iniciosDosSlots) {
        return reservas.deVagasDoAeroportoNosSlots(codigoAeroporto, iniciosDosSlots);
    }

    @Override
    public List<Reserva> reservasEntre(LocalDateTime inicio, LocalDateTime fim) {
        return reservas.comSlotEntre(inicio, fim);
    }

    @Override
    public List<Reserva> reservasDoPlano(Long planoId) {
        return reservas.doPlano(planoId);
    }

    @Override
    public void salvarTodas(List<? extends Reserva> novas) {
        reservas.saveAllAndFlush(novas);
    }

    @Override
    public int removerDoPlano(Long planoId) {
        return reservas.removerDoPlano(planoId);
    }
}
