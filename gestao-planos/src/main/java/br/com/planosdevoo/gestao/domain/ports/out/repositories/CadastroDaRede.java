package br.com.planosdevoo.gestao.domain.ports.out.repositories;

import br.com.planosdevoo.gestao.domain.model.rede.DadosDaAerovia;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDoAeroporto;

import java.util.List;
import java.util.Optional;

/**
 * Porta de saída: consulta ao cadastro da rede aérea (aeroportos, vagas cadastradas e aerovias).
 * <p>
 * A gestão de planos NÃO é dona desses dados. Todo acesso a eles passa por esta interface; a
 * implementação pode ser local (mesmo processo) ou remota (HTTP), sem mudar as regras de negócio.
 * <ul>
 *   <li>Recurso inexistente → {@code Optional.empty()};</li>
 *   <li>falha de comunicação ou indisponibilidade → {@code CadastroIndisponivelException}.</li>
 * </ul>
 */
public interface CadastroDaRede {

    Optional<DadosDoAeroporto> aeroporto(String codigo);

    Optional<DadosDaAerovia> aerovia(String id);

    List<DadosDoAeroporto> aeroportos();

    List<DadosDaAerovia> aerovias();
}
