package br.com.planosdevoo.gestao.infra.adapters.out.rede;

import br.com.planosdevoo.gestao.domain.model.comum.CadastroIndisponivelException;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDaAerovia;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDoAeroporto;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.CadastroDaRede;
import br.com.planosdevoo.gestao.infra.adapters.out.rede.dto.AeroportoDto;
import br.com.planosdevoo.gestao.infra.adapters.out.rede.dto.AeroviaDto;
import br.com.planosdevoo.gestao.infra.adapters.out.rede.dto.VagaDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * ETAPA 3 — adaptador REMOTO da porta {@link CadastroDaRede}: consulta o microsserviço {@code cadastro-rede}
 * por HTTP síncrono (JSON). Todos os detalhes de integração ficam aqui:
 * <ul>
 *   <li>descoberta: o {@link RestClient} é {@code @LoadBalanced} e usa o nome lógico {@code http://cadastro-rede},
 *       resolvido pelo Eureka;</li>
 *   <li>DTOs de transporte próprios ({@code dto/}), convertidos para os value objects do domínio;</li>
 *   <li>tempos de espera de conexão e leitura configurados ({@code app.cadastro.*});</li>
 *   <li>tratamento de falhas: 404 → {@code Optional.empty()} (recurso não existe); qualquer outra falha
 *       (5xx, tempo esgotado, conexão recusada, nenhuma instância no Eureka) → {@link CadastroIndisponivelException}
 *       (HTTP 503 na API da gestão). Assim "não encontrado" nunca é confundido com "não foi possível consultar".</li>
 * </ul>
 */
public class CadastroDaRedeHttp implements CadastroDaRede {

    private static final Logger LOG = LoggerFactory.getLogger(CadastroDaRedeHttp.class);
    private static final ParameterizedTypeReference<List<AeroportoDto>> LISTA_AEROPORTOS = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<List<AeroviaDto>> LISTA_AEROVIAS = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<List<VagaDto>> LISTA_VAGAS = new ParameterizedTypeReference<>() {
    };

    private final RestClient http;

    public CadastroDaRedeHttp(RestClient http) {
        this.http = http;
    }

    @Override
    public Optional<DadosDoAeroporto> aeroporto(String codigo) {
        return chamar("aeroporto " + codigo, () -> {
            try {
                AeroportoDto aeroporto = http.get().uri("/api/aeroportos/{codigo}", codigo).retrieve().body(AeroportoDto.class);
                return Optional.of(comVagas(aeroporto));
            } catch (HttpClientErrorException.NotFound e) {
                return Optional.empty();
            }
        });
    }

    @Override
    public Optional<DadosDaAerovia> aerovia(String id) {
        return chamar("aerovia " + id, () -> {
            try {
                AeroviaDto aerovia = http.get().uri("/api/aerovias/{id}", id).retrieve().body(AeroviaDto.class);
                return Optional.of(paraDominio(aerovia));
            } catch (HttpClientErrorException.NotFound e) {
                return Optional.empty();
            }
        });
    }

    @Override
    public List<DadosDoAeroporto> aeroportos() {
        return chamar("lista de aeroportos", () -> {
            List<AeroportoDto> aeroportos = http.get().uri("/api/aeroportos").retrieve().body(LISTA_AEROPORTOS);
            return aeroportos == null ? List.of() : aeroportos.stream().map(this::comVagas).toList();
        });
    }

    @Override
    public List<DadosDaAerovia> aerovias() {
        return chamar("lista de aerovias", () -> {
            List<AeroviaDto> aerovias = http.get().uri("/api/aerovias").retrieve().body(LISTA_AEROVIAS);
            return aerovias == null ? List.of() : aerovias.stream().map(CadastroDaRedeHttp::paraDominio).toList();
        });
    }

    private DadosDoAeroporto comVagas(AeroportoDto aeroporto) {
        List<VagaDto> vagas = http.get().uri("/api/aeroportos/{codigo}/vagas", aeroporto.codigo()).retrieve().body(LISTA_VAGAS);
        return new DadosDoAeroporto(aeroporto.codigo(), aeroporto.nome(),
                vagas == null ? List.of() : vagas.stream().map(VagaDto::numero).toList());
    }

    private static DadosDaAerovia paraDominio(AeroviaDto a) {
        return new DadosDaAerovia(a.id(), a.origem(), a.destino(), a.distanciaKm());
    }

    /** Converte qualquer falha de comunicação em {@link CadastroIndisponivelException}. */
    private static <T> T chamar(String descricao, Supplier<T> chamada) {
        try {
            return chamada.get();
        } catch (RestClientException | IllegalStateException e) {
            // RestClientException: 5xx, 4xx inesperado, tempo esgotado, conexão recusada, resposta ilegível.
            // IllegalStateException: o load balancer não encontrou nenhuma instância de cadastro-rede no Eureka.
            LOG.warn("Falha ao consultar {} no cadastro-rede: {}", descricao, e.toString());
            throw new CadastroIndisponivelException("Não foi possível consultar " + descricao
                    + " no serviço de cadastro da rede (" + e.getClass().getSimpleName() + ").", e);
        }
    }
}
