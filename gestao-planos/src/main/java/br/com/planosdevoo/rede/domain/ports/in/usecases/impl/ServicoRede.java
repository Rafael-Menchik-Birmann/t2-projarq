package br.com.planosdevoo.rede.domain.ports.in.usecases.impl;

import br.com.planosdevoo.rede.domain.model.Aeroporto;
import br.com.planosdevoo.rede.domain.model.Aerovia;
import br.com.planosdevoo.rede.domain.model.excecoes.RecursoDuplicadoException;
import br.com.planosdevoo.rede.domain.model.excecoes.RecursoNaoEncontradoException;
import br.com.planosdevoo.rede.domain.ports.in.usecases.CadastrarAeroportoCommand;
import br.com.planosdevoo.rede.domain.ports.in.usecases.CadastrarAeroportoUseCase;
import br.com.planosdevoo.rede.domain.ports.in.usecases.CadastrarAeroviaCommand;
import br.com.planosdevoo.rede.domain.ports.in.usecases.CadastrarAeroviaUseCase;
import br.com.planosdevoo.rede.domain.ports.in.usecases.ConsultarAeroportosUseCase;
import br.com.planosdevoo.rede.domain.ports.in.usecases.ConsultarAeroviasUseCase;
import br.com.planosdevoo.rede.domain.ports.out.repositories.RepositorioAeroportos;
import br.com.planosdevoo.rede.domain.ports.out.repositories.RepositorioAerovias;
import br.com.planosdevoo.rede.domain.ports.out.repositories.UnidadeDeTrabalho;

import java.util.List;

/**
 * Casos de uso do cadastro da rede aérea. Novos aeroportos e aerovias são apenas dados;
 * identificadores repetidos nunca substituem registros existentes; aerovias não são alteradas.
 */
public class ServicoRede implements ConsultarAeroportosUseCase, CadastrarAeroportoUseCase,
        ConsultarAeroviasUseCase, CadastrarAeroviaUseCase {

    private final RepositorioAeroportos aeroportos;
    private final RepositorioAerovias aerovias;
    private final UnidadeDeTrabalho unidadeDeTrabalho;

    public ServicoRede(RepositorioAeroportos aeroportos, RepositorioAerovias aerovias, UnidadeDeTrabalho unidadeDeTrabalho) {
        this.aeroportos = aeroportos;
        this.aerovias = aerovias;
        this.unidadeDeTrabalho = unidadeDeTrabalho;
    }

    @Override
    public List<Aeroporto> listarAeroportos() {
        return unidadeDeTrabalho.consultar(aeroportos::todos);
    }

    @Override
    public Aeroporto buscarAeroporto(String codigo) {
        return unidadeDeTrabalho.consultar(() -> aeroporto(codigo));
    }

    @Override
    public List<Integer> vagasDoAeroporto(String codigo) {
        return buscarAeroporto(codigo).getVagas();
    }

    @Override
    public Aeroporto cadastrar(CadastrarAeroportoCommand comando) {
        Aeroporto novo = new Aeroporto(comando.codigo(), comando.nome(), comando.quantidadeVagas());
        return unidadeDeTrabalho.executar(() -> {
            if (aeroportos.existe(novo.getCodigo())) {
                throw new RecursoDuplicadoException("Já existe aeroporto com o código " + novo.getCodigo() + ".");
            }
            return aeroportos.salvar(novo);
        });
    }

    @Override
    public List<Aerovia> listarAerovias(String origem, String destino) {
        return unidadeDeTrabalho.consultar(() -> aerovias.filtrar(normalizar(origem), normalizar(destino)));
    }

    @Override
    public Aerovia buscarAerovia(String id) {
        return unidadeDeTrabalho.consultar(() -> aerovias.porId(normalizar(id))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aerovia " + id + " não encontrada.")));
    }

    @Override
    public Aerovia cadastrar(CadastrarAeroviaCommand comando) {
        return unidadeDeTrabalho.executar(() -> {
            Aerovia nova = new Aerovia(comando.id(), aeroporto(comando.origem()).getCodigo(),
                    aeroporto(comando.destino()).getCodigo(), comando.distanciaKm());
            if (aerovias.existe(nova.getId())) {
                throw new RecursoDuplicadoException("Já existe aerovia com o identificador " + nova.getId()
                        + ". Aerovias não podem ser alteradas nem substituídas; use um novo identificador.");
            }
            return aerovias.salvar(nova);
        });
    }

    private Aeroporto aeroporto(String codigo) {
        return aeroportos.porCodigo(normalizar(codigo))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto " + codigo + " não encontrado."));
    }

    private static String normalizar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim().toUpperCase();
    }
}
