package br.com.planosdevoo.gestao.domain.ports.in.usecases.impl;

import br.com.planosdevoo.gestao.domain.model.comum.RecursoDuplicadoException;
import br.com.planosdevoo.gestao.domain.model.comum.RecursoNaoEncontradoException;
import br.com.planosdevoo.gestao.domain.model.frota.Aeronave;
import br.com.planosdevoo.gestao.domain.model.frota.Piloto;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.frota.CadastrarAeronaveCommand;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.frota.CadastrarAeronaveUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.frota.CadastrarPilotoCommand;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.frota.CadastrarPilotoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.frota.ConsultarAeronavesUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.frota.ConsultarPilotosUseCase;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioFrota;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.UnidadeDeTrabalho;

import java.util.List;

/** Casos de uso de frota (UC05, UC06). */
public class ServicoFrota implements ConsultarPilotosUseCase, CadastrarPilotoUseCase,
        ConsultarAeronavesUseCase, CadastrarAeronaveUseCase {

    private final RepositorioFrota frota;
    private final UnidadeDeTrabalho unidadeDeTrabalho;

    public ServicoFrota(RepositorioFrota frota, UnidadeDeTrabalho unidadeDeTrabalho) {
        this.frota = frota;
        this.unidadeDeTrabalho = unidadeDeTrabalho;
    }

    @Override
    public List<Piloto> listarPilotos() {
        return unidadeDeTrabalho.consultar(frota::pilotos);
    }

    @Override
    public Piloto buscarPiloto(Long id) {
        return unidadeDeTrabalho.consultar(() -> frota.piloto(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Piloto " + id + " não encontrado.")));
    }

    @Override
    public Piloto cadastrar(CadastrarPilotoCommand comando) {
        return unidadeDeTrabalho.executar(() -> frota.salvar(new Piloto(comando.nome())));
    }

    @Override
    public List<Aeronave> listarAeronaves() {
        return unidadeDeTrabalho.consultar(frota::aeronaves);
    }

    @Override
    public Aeronave buscarAeronave(String prefixo) {
        return unidadeDeTrabalho.consultar(() -> frota.aeronave(prefixo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeronave " + prefixo + " não encontrada.")));
    }

    @Override
    public Aeronave cadastrar(CadastrarAeronaveCommand comando) {
        Aeronave nova = comando.criar();
        return unidadeDeTrabalho.executar(() -> {
            if (frota.existeAeronave(nova.getPrefixo())) {
                throw new RecursoDuplicadoException("Já existe aeronave com o prefixo " + nova.getPrefixo() + ".");
            }
            return frota.salvar(nova);
        });
    }
}
