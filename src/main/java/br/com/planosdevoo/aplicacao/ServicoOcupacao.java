package br.com.planosdevoo.aplicacao;

import br.com.planosdevoo.aplicacao.dto.AltitudesDisponiveisDTO;
import br.com.planosdevoo.aplicacao.dto.Conversor;
import br.com.planosdevoo.aplicacao.dto.OcupacaoDoDiaDTO;
import br.com.planosdevoo.aplicacao.dto.VagasDisponiveisDTO;
import br.com.planosdevoo.dominio.ocupacao.ControleDeOcupacao;
import br.com.planosdevoo.dominio.ocupacao.RepositorioReservas;
import br.com.planosdevoo.dominio.ocupacao.Reserva;
import br.com.planosdevoo.dominio.ocupacao.ReservaAerovia;
import br.com.planosdevoo.dominio.ocupacao.ReservaVaga;
import br.com.planosdevoo.dominio.rede.Aeroporto;
import br.com.planosdevoo.dominio.rede.Aerovia;
import br.com.planosdevoo.dominio.rede.Altitude;
import br.com.planosdevoo.dominio.rede.RepositorioRede;
import br.com.planosdevoo.dominio.rede.Vaga;
import br.com.planosdevoo.dominio.tempo.IntervaloDeTempo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Consultas de disponibilidade (situação no momento da consulta; nada é reservado) e
 * panorama da ocupação de um dia.
 */
@Service
@Transactional(readOnly = true)
public class ServicoOcupacao {

    private final ControleDeOcupacao controleDeOcupacao;
    private final RepositorioRede rede;
    private final RepositorioReservas reservas;

    public ServicoOcupacao(ControleDeOcupacao controleDeOcupacao, RepositorioRede rede, RepositorioReservas reservas) {
        this.controleDeOcupacao = controleDeOcupacao;
        this.rede = rede;
        this.reservas = reservas;
    }

    public AltitudesDisponiveisDTO altitudesDisponiveis(String aeroviaId, LocalDateTime inicio, LocalDateTime fim) {
        Aerovia aerovia = rede.aerovia(aeroviaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aerovia " + aeroviaId + " não encontrada."));
        IntervaloDeTempo periodo = new IntervaloDeTempo(inicio, fim);
        List<Altitude> livres = controleDeOcupacao.altitudesDisponiveis(aerovia, periodo);
        Set<Altitude> livresSet = Set.copyOf(livres);
        return new AltitudesDisponiveisDTO(aerovia.getId(), aerovia.getOrigem().getCodigo(), aerovia.getDestino().getCodigo(),
                inicio, fim, Conversor.slots(periodo.slots()),
                livres.stream().map(Altitude::pes).toList(),
                Altitude.todas().stream().filter(a -> !livresSet.contains(a)).map(Altitude::pes).toList());
    }

    public VagasDisponiveisDTO vagasDisponiveis(String codigoAeroporto, LocalDateTime inicio, LocalDateTime fim) {
        Aeroporto aeroporto = rede.aeroporto(codigoAeroporto)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto " + codigoAeroporto + " não encontrado."));
        IntervaloDeTempo periodo = new IntervaloDeTempo(inicio, fim);
        List<Integer> livres = controleDeOcupacao.vagasDisponiveis(aeroporto, periodo).stream().map(Vaga::getNumero).toList();
        Set<Integer> livresSet = Set.copyOf(livres);
        List<Integer> ocupadas = aeroporto.getVagas().stream().map(Vaga::getNumero).filter(n -> !livresSet.contains(n)).toList();
        return new VagasDisponiveisDTO(aeroporto.getCodigo(), inicio, fim, Conversor.slots(periodo.slots()),
                aeroporto.quantidadeVagas(), livres.size(), livres, ocupadas);
    }

    public OcupacaoDoDiaDTO ocupacaoDoDia(LocalDate data) {
        List<Reserva> doDia = reservas.reservasEntre(data.atStartOfDay(), data.plusDays(1).atStartOfDay());

        List<OcupacaoDoDiaDTO.AeroviaOcupadaDTO> aerovias = rede.aerovias().stream()
                .map(av -> new OcupacaoDoDiaDTO.AeroviaOcupadaDTO(av.getId(), av.getOrigem().getCodigo(), av.getDestino().getCodigo(),
                        doDia.stream()
                                .filter(r -> r instanceof ReservaAerovia ra && ra.getAerovia().equals(av))
                                .map(r -> (ReservaAerovia) r)
                                .sorted(Comparator.comparing((ReservaAerovia r) -> r.getSlot().inicio()).thenComparing(r -> r.getAltitude().pes()))
                                .map(r -> new OcupacaoDoDiaDTO.ItemAltitude(r.getSlot().inicio(), r.getAltitude().pes(), r.getPlano().getId()))
                                .toList()))
                .toList();

        List<OcupacaoDoDiaDTO.AeroportoOcupadoDTO> aeroportos = rede.aeroportos().stream()
                .map(ap -> new OcupacaoDoDiaDTO.AeroportoOcupadoDTO(ap.getCodigo(),
                        doDia.stream()
                                .filter(r -> r instanceof ReservaVaga rv && rv.getVaga().getAeroporto().equals(ap))
                                .map(r -> (ReservaVaga) r)
                                .sorted(Comparator.comparing((ReservaVaga r) -> r.getSlot().inicio()).thenComparing(r -> r.getVaga().getNumero()))
                                .map(r -> new OcupacaoDoDiaDTO.ItemVaga(r.getSlot().inicio(), r.getVaga().getNumero(), r.getPlano().getId()))
                                .toList()))
                .toList();

        int comOcupacao = (int) aerovias.stream().filter(a -> !a.reservas().isEmpty()).count();
        return new OcupacaoDoDiaDTO(data, aerovias.size(), comOcupacao, aerovias, aeroportos);
    }
}
