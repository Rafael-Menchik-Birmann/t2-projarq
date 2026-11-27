package br.com.planosdevoo.registro.domain.ports.in.usecases.impl;

import br.com.planosdevoo.registro.domain.model.ConteudoInvalidoException;
import br.com.planosdevoo.registro.domain.model.RegistroDeAprovacao;
import br.com.planosdevoo.registro.domain.model.RegistroDuplicadoException;
import br.com.planosdevoo.registro.domain.model.RegistroNaoEncontradoException;
import br.com.planosdevoo.registro.domain.ports.in.usecases.ConsultarRegistrosUseCase;
import br.com.planosdevoo.registro.domain.ports.in.usecases.RegistrarAprovacaoCommand;
import br.com.planosdevoo.registro.domain.ports.in.usecases.RegistrarAprovacaoUseCase;
import br.com.planosdevoo.registro.domain.ports.in.usecases.ResultadoRegistro;
import br.com.planosdevoo.registro.domain.ports.out.repositories.RepositorioRegistros;
import br.com.planosdevoo.registro.domain.ports.out.repositories.UnidadeDeTrabalho;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Set;

/**
 * Casos de uso do registro. Idempotência em duas camadas: (1) verificação prévia por eventoId/planoId;
 * (2) restrições únicas no banco, para o caso de duas entregas simultâneas da mesma mensagem.
 */
public class ServicoRegistro implements RegistrarAprovacaoUseCase, ConsultarRegistrosUseCase {

    public static final Set<Integer> VERSOES_SUPORTADAS = Set.of(1);

    private final RepositorioRegistros registros;
    private final UnidadeDeTrabalho unidadeDeTrabalho;
    private final Clock relogio;

    public ServicoRegistro(RepositorioRegistros registros, UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio) {
        this.registros = registros;
        this.unidadeDeTrabalho = unidadeDeTrabalho;
        this.relogio = relogio;
    }

    @Override
    public ResultadoRegistro registrar(RegistrarAprovacaoCommand c) {
        if (!VERSOES_SUPORTADAS.contains(c.versaoContrato())) {
            throw new ConteudoInvalidoException("versão de contrato não suportada: " + c.versaoContrato());
        }
        RegistroDeAprovacao registro = new RegistroDeAprovacao(c.eventoId(), c.planoId(), c.versaoContrato(),
                c.aprovadoEm(), Instant.now(relogio), c.criador(), c.piloto(), c.aeronave(), c.origem(), c.destino(),
                c.partidaPrevista(), c.chegadaPrevista(), c.quantidadeTrechos(), c.conteudo());
        try {
            return unidadeDeTrabalho.executar(() -> {
                if (registros.existeEvento(c.eventoId()) || registros.existePlano(c.planoId())) {
                    return ResultadoRegistro.JA_REGISTRADO;
                }
                registros.salvar(registro);
                return ResultadoRegistro.REGISTRADO;
            });
        } catch (RegistroDuplicadoException concorrente) {
            return ResultadoRegistro.JA_REGISTRADO;
        }
    }

    @Override
    public List<RegistroDeAprovacao> listar() {
        return unidadeDeTrabalho.consultar(registros::todos);
    }

    @Override
    public RegistroDeAprovacao doPlano(Long planoId) {
        return unidadeDeTrabalho.consultar(() -> registros.doPlano(planoId))
                .orElseThrow(() -> new RegistroNaoEncontradoException("Não há registro de aprovação do plano " + planoId + "."));
    }
}
