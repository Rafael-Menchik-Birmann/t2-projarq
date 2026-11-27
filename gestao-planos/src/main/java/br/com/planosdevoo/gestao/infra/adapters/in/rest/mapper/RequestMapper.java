package br.com.planosdevoo.gestao.infra.adapters.in.rest.mapper;

import br.com.planosdevoo.gestao.domain.ports.in.usecases.frota.CadastrarAeronaveCommand;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.frota.CadastrarPilotoCommand;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.AoChegarCommand;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.DadosDoPlanoCommand;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.TrechoCommand;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.request.DadosDoPlanoRequest;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.request.NovaAeronaveRequest;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.request.NovoPilotoRequest;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.request.TrechoRequest;

/** Converte os DTOs de requisição (borda HTTP) em Commands do domínio. */
public final class RequestMapper {

    private RequestMapper() {
    }

    public static CadastrarPilotoCommand comando(NovoPilotoRequest r) {
        return new CadastrarPilotoCommand(r.nome());
    }

    public static CadastrarAeronaveCommand comando(NovaAeronaveRequest r) {
        return switch (r) {
            case NovaAeronaveRequest.Particular p -> new CadastrarAeronaveCommand.Particular(p.prefixo(),
                    p.velocidadeCruzeiroKmh(), p.autonomiaKm(), p.empresaManutencao());
            case NovaAeronaveRequest.Passageiros p -> new CadastrarAeronaveCommand.Passageiros(p.prefixo(),
                    p.velocidadeCruzeiroKmh(), p.autonomiaKm(), p.companhiaAerea(), p.capacidadePassageiros());
            case NovaAeronaveRequest.Carga c -> new CadastrarAeronaveCommand.Carga(c.prefixo(),
                    c.velocidadeCruzeiroKmh(), c.autonomiaKm(), c.companhiaAerea(), c.capacidadeCargaToneladas());
        };
    }

    public static DadosDoPlanoCommand comando(DadosDoPlanoRequest r) {
        return new DadosDoPlanoCommand(r.pilotoId(), r.aeronave(), maiusculas(r.origem()), maiusculas(r.destino()),
                r.partidaPrevista());
    }

    public static TrechoCommand comando(TrechoRequest r) {
        return new TrechoCommand(maiusculas(r.aerovia()), r.altitudePes(), r.entradaPrevista(),
                new AoChegarCommand(r.aoChegar().tipo(), r.aoChegar().vaga(), r.aoChegar().permanenciaMin()));
    }

    private static String maiusculas(String valor) {
        return valor == null ? null : valor.trim().toUpperCase();
    }
}
