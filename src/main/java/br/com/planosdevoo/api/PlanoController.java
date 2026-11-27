package br.com.planosdevoo.api;

import br.com.planosdevoo.aplicacao.ServicoAprovacao;
import br.com.planosdevoo.aplicacao.ServicoPlanos;
import br.com.planosdevoo.aplicacao.dto.AprovacaoDTO;
import br.com.planosdevoo.aplicacao.dto.CancelamentoDTO;
import br.com.planosdevoo.aplicacao.dto.DadosDoPlanoDTO;
import br.com.planosdevoo.aplicacao.dto.DadosDoTrechoDTO;
import br.com.planosdevoo.aplicacao.dto.PlanoDTO;
import br.com.planosdevoo.aplicacao.dto.ValidacaoDTO;
import br.com.planosdevoo.dominio.planos.SituacaoPlano;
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
import java.util.List;

@RestController
@RequestMapping("/api/planos")
@Tag(name = "Planos de voo", description = "Elaboração (UC07–UC12), consulta (UC13–UC14), validação, aprovação e cancelamento (UC17–UC19).")
public class PlanoController {

    private final ServicoPlanos servicoPlanos;
    private final ServicoAprovacao servicoAprovacao;

    public PlanoController(ServicoPlanos servicoPlanos, ServicoAprovacao servicoAprovacao) {
        this.servicoPlanos = servicoPlanos;
        this.servicoAprovacao = servicoAprovacao;
    }

    // ------------------------------------------------------------------ consulta

    @GetMapping
    @Operation(summary = "Lista planos, opcionalmente filtrando pela situação",
            description = "situacao = EM_EDICAO, APROVADO, CANCELADO ou ABANDONADO. Planos cancelados e abandonados continuam consultáveis.")
    public List<PlanoDTO> listar(@RequestParam(required = false) SituacaoPlano situacao) {
        return servicoPlanos.listar(situacao);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta um plano pelo identificador")
    public PlanoDTO buscar(@PathVariable Long id) {
        return servicoPlanos.buscar(id);
    }

    // ------------------------------------------------------------------ elaboração

    @PostMapping
    @Operation(summary = "Cria um plano (nasce EM_EDICAO, sem trechos)")
    public ResponseEntity<PlanoDTO> criar(@Valid @RequestBody DadosDoPlanoDTO dados) {
        PlanoDTO criado = servicoPlanos.criar(dados);
        return ResponseEntity.created(URI.create("/api/planos/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Altera piloto, aeronave, origem, destino e partida de um plano EM_EDICAO",
            description = "As chegadas dos trechos são recalculadas (a velocidade pode mudar com a aeronave); "
                    + "os horários de entrada informados não são alterados — a validação aponta incompatibilidades.")
    public PlanoDTO alterarDados(@PathVariable Long id, @Valid @RequestBody DadosDoPlanoDTO dados) {
        return servicoPlanos.alterarDados(id, dados);
    }

    @PostMapping("/{id}/trechos")
    @Operation(summary = "Inclui um trecho no fim do percurso",
            description = "Informe aerovia, altitude, entrada prevista e o que ocorre ao chegar (SOBREVOO ou POUSO com vaga e permanência). "
                    + "A chegada é calculada pelo sistema. Indicar uma vaga não a reserva.")
    public ResponseEntity<PlanoDTO> incluirTrecho(@PathVariable Long id, @Valid @RequestBody DadosDoTrechoDTO dados) {
        return ResponseEntity.status(201).body(servicoPlanos.incluirTrecho(id, dados));
    }

    @PutMapping("/{id}/trechos/{ordem}")
    @Operation(summary = "Substitui os dados do trecho na posição indicada (1 = primeiro)")
    public PlanoDTO alterarTrecho(@PathVariable Long id, @PathVariable int ordem, @Valid @RequestBody DadosDoTrechoDTO dados) {
        return servicoPlanos.alterarTrecho(id, ordem, dados);
    }

    @DeleteMapping("/{id}/trechos/{ordem}")
    @Operation(summary = "Remove o trecho na posição indicada; os seguintes são renumerados")
    public PlanoDTO removerTrecho(@PathVariable Long id, @PathVariable int ordem) {
        return servicoPlanos.removerTrecho(id, ordem);
    }

    @PostMapping("/{id}/abandono")
    @Operation(summary = "Abandona um plano EM_EDICAO (não há reservas a liberar)")
    public PlanoDTO abandonar(@PathVariable Long id) {
        return servicoPlanos.abandonar(id);
    }

    // ------------------------------------------------------------------ ocupação de recursos

    @GetMapping("/{id}/validacao")
    @Operation(summary = "Valida o plano (não altera a situação e não reserva recursos)",
            description = "Verifica percurso e horários, regras da aeronave, autonomia e disponibilidade no momento da consulta. "
                    + "Retorna todas as violações e os slots que seriam reservados.")
    public ValidacaoDTO validar(@PathVariable Long id) {
        return servicoAprovacao.validar(id);
    }

    @PostMapping("/{id}/aprovacao")
    @Operation(summary = "Aprova o plano, efetivando TODAS as reservas (operação integral)")
    @ApiResponse(responseCode = "200", description = "Plano APROVADO; reservas efetivadas")
    @ApiResponse(responseCode = "422", description = "Regras violadas; plano continua EM_EDICAO e nenhuma reserva é feita")
    @ApiResponse(responseCode = "409", description = "Plano não está EM_EDICAO, ou recurso reservado concorrentemente por outro plano")
    public AprovacaoDTO aprovar(@PathVariable Long id) {
        return servicoAprovacao.aprovar(id);
    }

    @PostMapping("/{id}/cancelamento")
    @Operation(summary = "Cancela um plano APROVADO cuja partida ainda não ocorreu, liberando as reservas")
    @ApiResponse(responseCode = "200", description = "Plano CANCELADO; reservas liberadas")
    @ApiResponse(responseCode = "409", description = "Plano não aprovado ou voo já executado (partida já ocorreu)")
    public CancelamentoDTO cancelar(@PathVariable Long id) {
        return servicoAprovacao.cancelar(id);
    }
}
