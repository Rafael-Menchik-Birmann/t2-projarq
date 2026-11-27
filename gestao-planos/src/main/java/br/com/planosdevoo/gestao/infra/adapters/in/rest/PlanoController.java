package br.com.planosdevoo.gestao.infra.adapters.in.rest;

import br.com.planosdevoo.gestao.domain.model.planos.SituacaoPlano;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.AprovarPlanoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.CancelarPlanoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.ValidarPlanoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.AbandonarPlanoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.AlterarDadosDoPlanoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.AlterarTrechoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.ConsultarPlanosUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.CriarPlanoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.IncluirTrechoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.RemoverTrechoUseCase;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.request.DadosDoPlanoRequest;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.request.TrechoRequest;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.AprovacaoResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.CancelamentoResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.PlanoResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.ValidacaoResponse;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.mapper.RequestMapper;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.mapper.ResponseMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.security.Principal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Adaptador de entrada REST dos planos. Converte DTOs em Commands, identifica o usuário autenticado
 * e aciona exclusivamente as portas de entrada (*UseCase).
 */
@RestController
@RequestMapping("/api/planos")
@Tag(name = "Planos de voo", description = "Elaboração (UC07–12), consulta (UC13–14), validação, aprovação e cancelamento (UC17–19).")
public class PlanoController {

    private final ConsultarPlanosUseCase consultar;
    private final CriarPlanoUseCase criar;
    private final AlterarDadosDoPlanoUseCase alterarDados;
    private final IncluirTrechoUseCase incluirTrecho;
    private final AlterarTrechoUseCase alterarTrecho;
    private final RemoverTrechoUseCase removerTrecho;
    private final AbandonarPlanoUseCase abandonar;
    private final ValidarPlanoUseCase validar;
    private final AprovarPlanoUseCase aprovar;
    private final CancelarPlanoUseCase cancelar;
    private final Clock relogio;

    public PlanoController(ConsultarPlanosUseCase consultar, CriarPlanoUseCase criar, AlterarDadosDoPlanoUseCase alterarDados,
                           IncluirTrechoUseCase incluirTrecho, AlterarTrechoUseCase alterarTrecho,
                           RemoverTrechoUseCase removerTrecho, AbandonarPlanoUseCase abandonar, ValidarPlanoUseCase validar,
                           AprovarPlanoUseCase aprovar, CancelarPlanoUseCase cancelar, Clock relogio) {
        this.consultar = consultar;
        this.criar = criar;
        this.alterarDados = alterarDados;
        this.incluirTrecho = incluirTrecho;
        this.alterarTrecho = alterarTrecho;
        this.removerTrecho = removerTrecho;
        this.abandonar = abandonar;
        this.validar = validar;
        this.aprovar = aprovar;
        this.cancelar = cancelar;
        this.relogio = relogio;
    }

    @GetMapping
    @Operation(summary = "Lista planos (qualquer usuário autenticado), opcionalmente por situação")
    public List<PlanoResponse> listar(@RequestParam(required = false) SituacaoPlano situacao) {
        return consultar.listar(situacao).stream().map(p -> ResponseMapper.plano(p, agora())).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta um plano pelo identificador")
    public PlanoResponse buscar(@PathVariable Long id) {
        return ResponseMapper.plano(consultar.buscar(id), agora());
    }

    @PostMapping
    @Operation(summary = "Cria um plano EM_EDICAO, pertencente ao usuário autenticado")
    public ResponseEntity<PlanoResponse> criar(@Valid @RequestBody DadosDoPlanoRequest dados, Principal usuario) {
        PlanoResponse criado = ResponseMapper.plano(criar.criar(RequestMapper.comando(dados), usuario.getName()), agora());
        return ResponseEntity.created(URI.create("/api/planos/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Altera os dados de um plano EM_EDICAO (somente o criador)")
    public PlanoResponse alterar(@PathVariable Long id, @Valid @RequestBody DadosDoPlanoRequest dados, Principal usuario) {
        return ResponseMapper.plano(alterarDados.alterar(id, RequestMapper.comando(dados), usuario.getName()), agora());
    }

    @PostMapping("/{id}/trechos")
    @Operation(summary = "Inclui um trecho no fim do percurso (a chegada é calculada; a vaga indicada não é reservada)")
    public ResponseEntity<PlanoResponse> incluirTrecho(@PathVariable Long id, @Valid @RequestBody TrechoRequest dados,
                                                       Principal usuario) {
        return ResponseEntity.status(201).body(
                ResponseMapper.plano(incluirTrecho.incluir(id, RequestMapper.comando(dados), usuario.getName()), agora()));
    }

    @PutMapping("/{id}/trechos/{ordem}")
    @Operation(summary = "Substitui os dados do trecho na posição indicada (1 = primeiro)")
    public PlanoResponse alterarTrecho(@PathVariable Long id, @PathVariable int ordem, @Valid @RequestBody TrechoRequest dados,
                                       Principal usuario) {
        return ResponseMapper.plano(alterarTrecho.alterar(id, ordem, RequestMapper.comando(dados), usuario.getName()), agora());
    }

    @DeleteMapping("/{id}/trechos/{ordem}")
    @Operation(summary = "Remove o trecho na posição indicada; os seguintes são renumerados")
    public PlanoResponse removerTrecho(@PathVariable Long id, @PathVariable int ordem, Principal usuario) {
        return ResponseMapper.plano(removerTrecho.remover(id, ordem, usuario.getName()), agora());
    }

    @PostMapping("/{id}/abandono")
    @Operation(summary = "Abandona um plano EM_EDICAO (não há reservas a liberar)")
    public PlanoResponse abandonar(@PathVariable Long id, Principal usuario) {
        return ResponseMapper.plano(abandonar.abandonar(id, usuario.getName()), agora());
    }

    @GetMapping("/{id}/validacao")
    @Operation(summary = "Valida o plano (não altera a situação e não reserva recursos)")
    @ApiResponse(responseCode = "503", description = "Cadastro da rede indisponível: a validação não é concluída")
    public ValidacaoResponse validar(@PathVariable Long id, Principal usuario) {
        return ResponseMapper.validacao(validar.validar(id, usuario.getName()));
    }

    @PostMapping("/{id}/aprovacao")
    @Operation(summary = "Aprova o plano, efetivando TODAS as reservas (operação integral)")
    @ApiResponse(responseCode = "200", description = "Plano APROVADO; reservas efetivadas; aprovação registrada para publicação")
    @ApiResponse(responseCode = "422", description = "Regras violadas; plano continua EM_EDICAO e nenhuma reserva é feita")
    @ApiResponse(responseCode = "409", description = "Plano fora de edição, ou recurso reservado concorrentemente")
    @ApiResponse(responseCode = "403", description = "O usuário não é o criador do plano")
    @ApiResponse(responseCode = "503", description = "Cadastro da rede indisponível: nada é aprovado")
    public AprovacaoResponse aprovar(@PathVariable Long id, Principal usuario) {
        return ResponseMapper.aprovacao(aprovar.aprovar(id, usuario.getName()), agora());
    }

    @PostMapping("/{id}/cancelamento")
    @Operation(summary = "Cancela um plano APROVADO cuja partida ainda não ocorreu, liberando as reservas")
    public CancelamentoResponse cancelar(@PathVariable Long id, Principal usuario) {
        return ResponseMapper.cancelamento(cancelar.cancelar(id, usuario.getName()), agora());
    }

    private LocalDateTime agora() {
        return LocalDateTime.now(relogio);
    }
}
