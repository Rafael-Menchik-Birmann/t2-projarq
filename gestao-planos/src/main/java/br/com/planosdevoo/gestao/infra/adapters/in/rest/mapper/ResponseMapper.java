package br.com.planosdevoo.gestao.infra.adapters.in.rest.mapper;

import br.com.planosdevoo.gestao.domain.model.frota.Aeronave;
import br.com.planosdevoo.gestao.domain.model.frota.AeronaveCarga;
import br.com.planosdevoo.gestao.domain.model.frota.AeronaveComercial;
import br.com.planosdevoo.gestao.domain.model.frota.AeronaveParticular;
import br.com.planosdevoo.gestao.domain.model.frota.AeronavePassageiros;
import br.com.planosdevoo.gestao.domain.model.frota.Piloto;
import br.com.planosdevoo.gestao.domain.model.frota.regras.RegraOperacao;
import br.com.planosdevoo.gestao.domain.model.ocupacao.NecessidadesDeRecursos;
import br.com.planosdevoo.gestao.domain.model.ocupacao.OcupacaoDoDia;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.planos.Pouso;
import br.com.planosdevoo.gestao.domain.model.planos.Trecho;
import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.tempo.IntervaloDeTempo;
import br.com.planosdevoo.gestao.domain.model.tempo.SlotHorario;
import br.com.planosdevoo.gestao.domain.model.validacao.ResultadoValidacao;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.AltitudesDisponiveis;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.ResultadoAprovacao;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.ResultadoCancelamento;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.VagasDisponiveis;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.AeronaveResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.AltitudesDisponiveisResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.AprovacaoResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.CancelamentoResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.OcupacaoDoDiaResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.PilotoResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.PlanoResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.RecursosResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.SlotResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.TrechoResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.VagasDisponiveisResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.ValidacaoResponse;

import java.time.LocalDateTime;
import java.util.List;

/** Converte objetos do domínio em DTOs de resposta (o domínio nunca é serializado diretamente). */
public final class ResponseMapper {

    private ResponseMapper() {
    }

    public static PilotoResponse piloto(Piloto p) {
        return new PilotoResponse(p.getId(), p.getNome());
    }

    public static AeronaveResponse aeronave(Aeronave a) {
        String empresa = a instanceof AeronaveParticular p ? p.getEmpresaManutencao() : null;
        String companhia = a instanceof AeronaveComercial c ? c.getCompanhiaAerea() : null;
        Integer passageiros = a instanceof AeronavePassageiros p ? p.getCapacidadePassageiros() : null;
        Double carga = a instanceof AeronaveCarga c ? c.getCapacidadeCargaToneladas() : null;
        return new AeronaveResponse(a.getPrefixo(), a.categoria(), a.getVelocidadeCruzeiroKmh(), a.getAutonomiaKm(),
                a.limiteSemReabastecerKm(), empresa, companhia, passageiros, carga,
                a.regrasDeOperacao().stream().map(RegraOperacao::descricao).toList());
    }

    public static PlanoResponse plano(PlanoDeVoo p, LocalDateTime agora) {
        Aeronave a = p.getAeronave();
        return new PlanoResponse(p.getId(), p.getSituacao(), p.foiExecutado(agora), p.getCriador(), piloto(p.getPiloto()),
                new PlanoResponse.AeronaveResumo(a.getPrefixo(), a.categoria(), a.getVelocidadeCruzeiroKmh(), a.getAutonomiaKm()),
                p.getOrigem(), p.getDestino(), p.getPartidaPrevista(), p.chegadaAoDestino().orElse(null), p.getAprovadoEm(),
                p.getPercurso().stream().map(ResponseMapper::trecho).toList());
    }

    public static TrechoResponse trecho(Trecho t) {
        TrechoResponse.AoChegarDetalhe aoChegar;
        if (t.getAoChegar() instanceof Pouso pouso) {
            IntervaloDeTempo solo = pouso.periodoEmSolo(t.getChegada());
            aoChegar = new TrechoResponse.AoChegarDetalhe(pouso.tipo(), t.destino(), pouso.vaga().numero(),
                    pouso.permanenciaMin(), solo.inicio(), solo.fim());
        } else {
            aoChegar = new TrechoResponse.AoChegarDetalhe(t.getAoChegar().tipo(), t.destino(), null, null, null, null);
        }
        return new TrechoResponse(t.getOrdem(), t.getAerovia().id(), t.origem(), t.destino(), t.getAerovia().distanciaKm(),
                t.getAltitude().pes(), t.getEntradaPrevista(), t.tempoDeVoo().toMinutes(), t.getChegada(), aoChegar,
                t.entradaEsperadaNaProxima());
    }

    public static ValidacaoResponse validacao(ResultadoValidacao r) {
        return new ValidacaoResponse(r.planoId(), r.valido(),
                r.violacoes().stream().map(v -> new ValidacaoResponse.ViolacaoResponse(v.categoria().name(), v.codigo(),
                        v.trecho(), v.mensagem())).toList(),
                recursos(r.recursosNecessarios()));
    }

    public static AprovacaoResponse aprovacao(ResultadoAprovacao r, LocalDateTime agora) {
        return new AprovacaoResponse(plano(r.plano(), agora), r.reservasEfetivadas(), recursos(r.recursosReservados()));
    }

    public static CancelamentoResponse cancelamento(ResultadoCancelamento r, LocalDateTime agora) {
        return new CancelamentoResponse(plano(r.plano(), agora), r.reservasLiberadas());
    }

    public static RecursosResponse recursos(NecessidadesDeRecursos n) {
        return new RecursosResponse(
                n.altitudes().stream().map(u -> new RecursosResponse.UsoAltitude(u.trecho(), u.aeroviaId(),
                        u.altitude().pes(), slots(u.slots()))).toList(),
                n.vagas().stream().map(u -> new RecursosResponse.UsoVaga(u.trecho(), u.vaga().aeroporto(),
                        u.vaga().numero(), slots(u.slots()))).toList());
    }

    public static AltitudesDisponiveisResponse altitudes(AltitudesDisponiveis d) {
        return new AltitudesDisponiveisResponse(d.aerovia().id(), d.aerovia().origem(), d.aerovia().destino(),
                d.periodo().inicio(), d.periodo().fim(), slots(d.periodo().slots()),
                d.livres().stream().map(Altitude::pes).toList(), d.ocupadas().stream().map(Altitude::pes).toList());
    }

    public static VagasDisponiveisResponse vagas(VagasDisponiveis d) {
        return new VagasDisponiveisResponse(d.aeroporto().codigo(), d.periodo().inicio(), d.periodo().fim(),
                slots(d.periodo().slots()), d.aeroporto().vagas().size(), d.livres().size(), d.livres(), d.ocupadas());
    }

    public static OcupacaoDoDiaResponse ocupacao(OcupacaoDoDia o) {
        return new OcupacaoDoDiaResponse(o.data(), o.totalDeAerovias(), o.aeroviasComOcupacao(),
                o.aerovias().stream().map(a -> new OcupacaoDoDiaResponse.AeroviaOcupada(a.aerovia().id(), a.aerovia().origem(),
                        a.aerovia().destino(), a.reservas().stream().map(r -> new OcupacaoDoDiaResponse.ItemAltitude(
                        r.slot().inicio(), r.altitude().pes(), r.planoId())).toList())).toList(),
                o.aeroportos().stream().map(a -> new OcupacaoDoDiaResponse.AeroportoOcupado(a.aeroporto().codigo(),
                        a.reservas().stream().map(r -> new OcupacaoDoDiaResponse.ItemVaga(r.slot().inicio(),
                                r.vaga().numero(), r.planoId())).toList())).toList());
    }

    public static List<SlotResponse> slots(List<SlotHorario> slots) {
        return slots.stream().map(s -> new SlotResponse(s.inicio(), s.fim())).toList();
    }
}
