package br.com.planosdevoo.gestao.infra.adapters.out.rede;

import br.com.planosdevoo.gestao.domain.model.rede.DadosDaAerovia;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDoAeroporto;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.CadastroDaRede;
import br.com.planosdevoo.rede.domain.model.Aeroporto;
import br.com.planosdevoo.rede.domain.model.Aerovia;
import br.com.planosdevoo.rede.domain.model.excecoes.RecursoNaoEncontradoException;
import br.com.planosdevoo.rede.domain.ports.in.usecases.ConsultarAeroportosUseCase;
import br.com.planosdevoo.rede.domain.ports.in.usecases.ConsultarAeroviasUseCase;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * ETAPA 1 — adaptador LOCAL da porta {@link CadastroDaRede}: chama, no mesmo processo, as portas de
 * entrada do módulo de cadastro da rede (que ainda roda dentro do monólito). Na etapa 3 este adaptador é
 * substituído por um cliente HTTP do microsserviço de cadastro, sem tocar nas regras de negócio.
 */
@Component
public class CadastroDaRedeLocal implements CadastroDaRede {

    private final ConsultarAeroportosUseCase aeroportos;
    private final ConsultarAeroviasUseCase aerovias;

    public CadastroDaRedeLocal(ConsultarAeroportosUseCase aeroportos, ConsultarAeroviasUseCase aerovias) {
        this.aeroportos = aeroportos;
        this.aerovias = aerovias;
    }

    @Override
    public Optional<DadosDoAeroporto> aeroporto(String codigo) {
        return seExistir(() -> paraGestao(aeroportos.buscarAeroporto(codigo)));
    }

    @Override
    public Optional<DadosDaAerovia> aerovia(String id) {
        return seExistir(() -> paraGestao(aerovias.buscarAerovia(id)));
    }

    @Override
    public List<DadosDoAeroporto> aeroportos() {
        return aeroportos.listarAeroportos().stream().map(CadastroDaRedeLocal::paraGestao).toList();
    }

    @Override
    public List<DadosDaAerovia> aerovias() {
        return aerovias.listarAerovias(null, null).stream().map(CadastroDaRedeLocal::paraGestao).toList();
    }

    private static <T> Optional<T> seExistir(Supplier<T> busca) {
        try {
            return Optional.of(busca.get());
        } catch (RecursoNaoEncontradoException e) {
            return Optional.empty();
        }
    }

    private static DadosDoAeroporto paraGestao(Aeroporto a) {
        return new DadosDoAeroporto(a.getCodigo(), a.getNome(), a.getVagas());
    }

    private static DadosDaAerovia paraGestao(Aerovia a) {
        return new DadosDaAerovia(a.getId(), a.getOrigem(), a.getDestino(), a.getDistanciaKm());
    }
}
