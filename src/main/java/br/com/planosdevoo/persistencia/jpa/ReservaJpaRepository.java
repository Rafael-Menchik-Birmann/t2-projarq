package br.com.planosdevoo.persistencia.jpa;

import br.com.planosdevoo.dominio.ocupacao.Reserva;
import br.com.planosdevoo.dominio.ocupacao.ReservaAerovia;
import br.com.planosdevoo.dominio.ocupacao.ReservaVaga;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface ReservaJpaRepository extends JpaRepository<Reserva, Long> {

    @Query("select r from ReservaAerovia r where r.aerovia.id = :aerovia and r.slotInicio in :slots")
    List<ReservaAerovia> daAeroviaNosSlots(@Param("aerovia") String aeroviaId,
                                          @Param("slots") Collection<LocalDateTime> slots);

    @Query("select r from ReservaVaga r where r.vaga.aeroporto.codigo = :aeroporto and r.slotInicio in :slots")
    List<ReservaVaga> deVagasDoAeroportoNosSlots(@Param("aeroporto") String codigoAeroporto,
                                                @Param("slots") Collection<LocalDateTime> slots);

    @Query("select r from Reserva r where r.slotInicio >= :inicio and r.slotInicio < :fim order by r.slotInicio, r.id")
    List<Reserva> comSlotEntre(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("select r from Reserva r where r.plano.id = :plano order by r.slotInicio, r.id")
    List<Reserva> doPlano(@Param("plano") Long planoId);

    @Modifying(flushAutomatically = true, clearAutomatically = false)
    @Query("delete from Reserva r where r.plano.id = :plano")
    int removerDoPlano(@Param("plano") Long planoId);
}
