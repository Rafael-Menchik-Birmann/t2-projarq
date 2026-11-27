package br.com.planosdevoo.aplicacao;

import br.com.planosdevoo.aplicacao.dto.AeroportoDTO;
import br.com.planosdevoo.aplicacao.dto.AeroviaDTO;
import br.com.planosdevoo.aplicacao.dto.Conversor;
import br.com.planosdevoo.aplicacao.dto.NovaAeroviaDTO;
import br.com.planosdevoo.aplicacao.dto.NovoAeroportoDTO;
import br.com.planosdevoo.dominio.rede.Aeroporto;
import br.com.planosdevoo.dominio.rede.Aerovia;
import br.com.planosdevoo.dominio.rede.RepositorioRede;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Casos de uso da rede aérea: consulta e cadastro de aeroportos e aerovias.
 * Novos aeroportos/aerovias são apenas dados — nenhuma lógica muda ao incorporá-los.
 * Aerovias não podem ser alteradas nem excluídas (não há operação para isso).
 */
@Service
@Transactional(readOnly = true)
public class ServicoRede {

    private final RepositorioRede rede;

    public ServicoRede(RepositorioRede rede) {
        this.rede = rede;
    }

    public List<AeroportoDTO> listarAeroportos() {
        return rede.aeroportos().stream().map(Conversor::aeroporto).toList();
    }

    public AeroportoDTO buscarAeroporto(String codigo) {
        return Conversor.aeroporto(aeroporto(codigo));
    }

    @Transactional
    public AeroportoDTO cadastrarAeroporto(NovoAeroportoDTO dados) {
        if (rede.existeAeroporto(dados.codigo())) {
            throw new RecursoDuplicadoException("Já existe aeroporto com o código " + dados.codigo().trim().toUpperCase() + ".");
        }
        Aeroporto novo = new Aeroporto(dados.codigo(), dados.nome(), dados.quantidadeVagas());
        return Conversor.aeroporto(rede.salvar(novo));
    }

    public List<AeroviaDTO> listarAerovias() {
        return rede.aerovias().stream().map(Conversor::aerovia).toList();
    }

    public AeroviaDTO buscarAerovia(String id) {
        return Conversor.aerovia(aerovia(id));
    }

    @Transactional
    public AeroviaDTO cadastrarAerovia(NovaAeroviaDTO dados) {
        if (rede.existeAerovia(dados.id())) {
            throw new RecursoDuplicadoException("Já existe aerovia com o identificador " + dados.id().trim().toUpperCase()
                    + ". Aerovias não podem ser alteradas nem substituídas; use um novo identificador.");
        }
        Aerovia nova = new Aerovia(dados.id(), aeroporto(dados.origem()), aeroporto(dados.destino()), dados.distanciaKm());
        return Conversor.aerovia(rede.salvar(nova));
    }

    // ---- auxiliares

    private Aeroporto aeroporto(String codigo) {
        return rede.aeroporto(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto " + codigo + " não encontrado."));
    }

    private Aerovia aerovia(String id) {
        return rede.aerovia(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aerovia " + id + " não encontrada."));
    }
}
