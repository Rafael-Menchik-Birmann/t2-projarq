package br.com.planosdevoo.aplicacao.dto;

import br.com.planosdevoo.dominio.frota.Aeronave;
import br.com.planosdevoo.dominio.frota.AeronaveCarga;
import br.com.planosdevoo.dominio.frota.AeronaveComercial;
import br.com.planosdevoo.dominio.frota.AeronaveParticular;
import br.com.planosdevoo.dominio.frota.AeronavePassageiros;
import br.com.planosdevoo.dominio.frota.Piloto;
import br.com.planosdevoo.dominio.frota.regras.RegraOperacao;
import br.com.planosdevoo.dominio.ocupacao.NecessidadesDeRecursos;
import br.com.planosdevoo.dominio.planos.PlanoDeVoo;
import br.com.planosdevoo.dominio.planos.Pouso;
import br.com.planosdevoo.dominio.planos.Trecho;
import br.com.planosdevoo.dominio.rede.Aeroporto;
import br.com.planosdevoo.dominio.rede.Aerovia;
import br.com.planosdevoo.dominio.tempo.IntervaloDeTempo;
import br.com.planosdevoo.dominio.tempo.SlotHorario;
import br.com.planosdevoo.dominio.validacao.ResultadoValidacao;

import java.time.LocalDateTime;
import java.util.List;

/** Conversões do modelo de domínio para os DTOs expostos pela API. */
public final class Conversor {

    private Conversor() {
    }

    public static AeroportoDTO aeroporto(Aeroporto a) {
        return new AeroportoDTO(a.getCodigo(), a.getNome(), a.quantidadeVagas());
    }

    public static AeroviaDTO aerovia(Aerovia a) {
        return new AeroviaDTO(a.getId(), a.getOrigem().getCodigo(), a.getDestino().getCodigo(), a.getDistanciaKm());
    }

    public static PilotoDTO piloto(Piloto p) {
        return new PilotoDTO(p.getId(), p.getNome());
    }

    public static AeronaveDTO aeronave(Aeronave a) {
        String empresaManutencao = a instanceof AeronaveParticular p ? p.getEmpresaManutencao() : null;
        String companhia = a instanceof AeronaveComercial c ? c.getCompanhiaAerea() : null;
        Integer passageiros = a instanceof AeronavePassageiros p ? p.getCapacidadePassageiros() : null;
        Double carga = a instanceof AeronaveCarga c ? c.getCapacidadeCargaToneladas() : null;
        return new AeronaveDTO(a.getPrefixo(), a.categoria(), a.getVelocidadeCruzeiroKmh(), a.getAutonomiaKm(),
                a.limiteSemReabastecerKm(), empresaManutencao, companhia, passageiros, carga,
                a.regrasDeOperacao().stream().map(RegraOperacao::descricao).toList());
    }

    public static PlanoDTO plano(PlanoDeVoo p, LocalDateTime agora) {
        Aeronave a = p.getAeronave();
        return new PlanoDTO(
                p.getId(),
                p.getSituacao(),
                p.foiExecutado(agora),
                piloto(p.getPiloto()),
                new PlanoDTO.AeronaveResumoDTO(a.getPrefixo(), a.categoria(), a.getVelocidadeCruzeiroKmh(), a.getAutonomiaKm()),
                p.getOrigem().getCodigo(),
                p.getDestino().getCodigo(),
                p.getPartidaPrevista(),
                p.chegadaAoDestino().orElse(null),
                p.getPercurso().stream().map(Conversor::trecho).toList());
    }

    public static TrechoDTO trecho(Trecho t) {
        TrechoDTO.AoChegarDetalheDTO aoChegar;
        if (t.getAoChegar() instanceof Pouso pouso) {
            IntervaloDeTempo solo = pouso.periodoEmSolo(t.getChegada());
            aoChegar = new TrechoDTO.AoChegarDetalheDTO(pouso.tipo(), t.destino().getCodigo(), pouso.getVaga().getNumero(),
                    pouso.getPermanenciaMin(), solo.inicio(), solo.fim());
        } else {
            aoChegar = new TrechoDTO.AoChegarDetalheDTO(t.getAoChegar().tipo(), t.destino().getCodigo(), null, null, null, null);
        }
        return new TrechoDTO(t.getOrdem(), t.getAerovia().getId(), t.origem().getCodigo(), t.destino().getCodigo(),
                t.getAerovia().getDistanciaKm(), t.getAltitude().pes(), t.getEntradaPrevista(), t.tempoDeVoo().toMinutes(),
                t.getChegada(), aoChegar, t.entradaEsperadaNaProxima());
    }

    public static ValidacaoDTO validacao(ResultadoValidacao r) {
        return new ValidacaoDTO(r.planoId(), r.valido(), r.violacoes(), recursos(r.recursosNecessarios()));
    }

    public static RecursosDTO recursos(NecessidadesDeRecursos n) {
        return new RecursosDTO(
                n.altitudes().stream().map(u -> new RecursosDTO.UsoAltitudeDTO(u.trecho(), u.aerovia().getId(),
                        u.altitude().pes(), slots(u.slots()))).toList(),
                n.vagas().stream().map(u -> new RecursosDTO.UsoVagaDTO(u.trecho(), u.vaga().getAeroporto().getCodigo(),
                        u.vaga().getNumero(), slots(u.slots()))).toList());
    }

    public static List<SlotDTO> slots(List<SlotHorario> slots) {
        return slots.stream().map(s -> new SlotDTO(s.inicio(), s.fim())).toList();
    }
}
