package br.com.planosdevoo.aplicacao;

import br.com.planosdevoo.aplicacao.dto.AoChegarDTO;
import br.com.planosdevoo.aplicacao.dto.Conversor;
import br.com.planosdevoo.aplicacao.dto.DadosDoPlanoDTO;
import br.com.planosdevoo.aplicacao.dto.DadosDoTrechoDTO;
import br.com.planosdevoo.aplicacao.dto.PlanoDTO;
import br.com.planosdevoo.dominio.comum.RegraDeNegocioException;
import br.com.planosdevoo.dominio.frota.Aeronave;
import br.com.planosdevoo.dominio.frota.Piloto;
import br.com.planosdevoo.dominio.frota.RepositorioFrota;
import br.com.planosdevoo.dominio.planos.PassagemAeroporto;
import br.com.planosdevoo.dominio.planos.PlanoDeVoo;
import br.com.planosdevoo.dominio.planos.Pouso;
import br.com.planosdevoo.dominio.planos.RepositorioPlanos;
import br.com.planosdevoo.dominio.planos.SituacaoPlano;
import br.com.planosdevoo.dominio.planos.Sobrevoo;
import br.com.planosdevoo.dominio.planos.Trecho;
import br.com.planosdevoo.dominio.rede.Aeroporto;
import br.com.planosdevoo.dominio.rede.Aerovia;
import br.com.planosdevoo.dominio.rede.Altitude;
import br.com.planosdevoo.dominio.rede.RepositorioRede;
import br.com.planosdevoo.dominio.rede.Vaga;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Casos de uso de elaboração do plano: criar, alterar dados, incluir/alterar/remover trechos,
 * abandonar e consultar. Nenhuma dessas operações reserva recursos.
 * As regras de estado (somente EM_EDICAO pode ser modificado) ficam no próprio agregado.
 */
@Service
@Transactional(readOnly = true)
public class ServicoPlanos {

    private final RepositorioPlanos planos;
    private final RepositorioFrota frota;
    private final RepositorioRede rede;
    private final Clock relogio;

    public ServicoPlanos(RepositorioPlanos planos, RepositorioFrota frota, RepositorioRede rede, Clock relogio) {
        this.planos = planos;
        this.frota = frota;
        this.rede = rede;
        this.relogio = relogio;
    }

    // ------------------------------------------------------------------ consultas

    public PlanoDTO buscar(Long id) {
        return dto(plano(id));
    }

    public List<PlanoDTO> listar(SituacaoPlano situacao) {
        List<PlanoDeVoo> encontrados = situacao == null ? planos.todos() : planos.porSituacao(situacao);
        return encontrados.stream().map(this::dto).toList();
    }

    // ------------------------------------------------------------------ elaboração

    @Transactional
    public PlanoDTO criar(DadosDoPlanoDTO dados) {
        PlanoDeVoo plano = new PlanoDeVoo(piloto(dados.pilotoId()), aeronave(dados.aeronave()),
                aeroporto(dados.origem()), aeroporto(dados.destino()), dados.partidaPrevista());
        return dto(planos.salvar(plano));
    }

    @Transactional
    public PlanoDTO alterarDados(Long id, DadosDoPlanoDTO dados) {
        PlanoDeVoo plano = planoParaAlteracao(id);
        plano.alterarDados(piloto(dados.pilotoId()), aeronave(dados.aeronave()),
                aeroporto(dados.origem()), aeroporto(dados.destino()), dados.partidaPrevista());
        return dto(planos.salvar(plano));
    }

    @Transactional
    public PlanoDTO incluirTrecho(Long id, DadosDoTrechoDTO dados) {
        PlanoDeVoo plano = planoParaAlteracao(id);
        plano.incluirTrecho(montarTrecho(dados));
        return dto(planos.salvar(plano));
    }

    @Transactional
    public PlanoDTO alterarTrecho(Long id, int ordem, DadosDoTrechoDTO dados) {
        PlanoDeVoo plano = planoParaAlteracao(id);
        plano.alterarTrecho(ordem, montarTrecho(dados));
        return dto(planos.salvar(plano));
    }

    @Transactional
    public PlanoDTO removerTrecho(Long id, int ordem) {
        PlanoDeVoo plano = planoParaAlteracao(id);
        plano.removerTrecho(ordem);
        return dto(planos.salvar(plano));
    }

    @Transactional
    public PlanoDTO abandonar(Long id) {
        PlanoDeVoo plano = planoParaAlteracao(id);
        plano.abandonar();
        return dto(planos.salvar(plano));
    }

    // ------------------------------------------------------------------ auxiliares

    private Trecho montarTrecho(DadosDoTrechoDTO dados) {
        Aerovia aerovia = rede.aerovia(dados.aerovia())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aerovia " + dados.aerovia() + " não encontrada."));
        return new Trecho(aerovia, Altitude.de(dados.altitudePes()), dados.entradaPrevista(),
                passagem(aerovia.getDestino(), dados.aoChegar()));
    }

    private PassagemAeroporto passagem(Aeroporto destinoDaAerovia, AoChegarDTO aoChegar) {
        return switch (aoChegar.tipo()) {
            case SOBREVOO -> {
                if (aoChegar.vaga() != null || aoChegar.permanenciaMin() != null) {
                    throw new RegraDeNegocioException("Sobrevoo não utiliza vaga nem possui tempo de permanência.");
                }
                yield new Sobrevoo();
            }
            case POUSO -> {
                if (aoChegar.vaga() == null || aoChegar.permanenciaMin() == null) {
                    throw new RegraDeNegocioException("Para POUSO informe a vaga pretendida e o tempo de permanência (min).");
                }
                Vaga vaga = rede.vaga(destinoDaAerovia.getCodigo(), aoChegar.vaga())
                        .orElseThrow(() -> new RegraDeNegocioException("O aeroporto " + destinoDaAerovia.getCodigo()
                                + " não possui a vaga " + aoChegar.vaga() + "."));
                yield new Pouso(vaga, aoChegar.permanenciaMin());
            }
        };
    }

    private PlanoDeVoo plano(Long id) {
        return planos.porId(id).orElseThrow(() -> new RecursoNaoEncontradoException("Plano " + id + " não encontrado."));
    }

    private PlanoDeVoo planoParaAlteracao(Long id) {
        return planos.porIdParaAlteracao(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano " + id + " não encontrado."));
    }

    private Piloto piloto(Long id) {
        return frota.piloto(id).orElseThrow(() -> new RecursoNaoEncontradoException("Piloto " + id + " não encontrado."));
    }

    private Aeronave aeronave(String prefixo) {
        return frota.aeronave(prefixo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeronave " + prefixo + " não encontrada."));
    }

    private Aeroporto aeroporto(String codigo) {
        return rede.aeroporto(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto " + codigo + " não encontrado."));
    }

    private PlanoDTO dto(PlanoDeVoo plano) {
        return Conversor.plano(plano, LocalDateTime.now(relogio));
    }
}
