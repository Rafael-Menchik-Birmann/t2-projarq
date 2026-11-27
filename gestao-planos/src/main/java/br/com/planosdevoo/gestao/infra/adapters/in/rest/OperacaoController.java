package br.com.planosdevoo.gestao.infra.adapters.in.rest;

import br.com.planosdevoo.gestao.domain.ports.in.usecases.registro.ConsultarPublicacoesUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.registro.ReenviarAprovacaoUseCase;
import br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response.PublicacaoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/operacao/publicacoes")
@Tag(name = "Operação — comunicação das aprovações",
        description = "Diagnóstico do outbox transacional e reenvio manual (recuperação / demonstração de reentrega).")
public class OperacaoController {

    private final ConsultarPublicacoesUseCase consultar;
    private final ReenviarAprovacaoUseCase reenviar;

    public OperacaoController(ConsultarPublicacoesUseCase consultar, ReenviarAprovacaoUseCase reenviar) {
        this.consultar = consultar;
        this.reenviar = reenviar;
    }

    @GetMapping
    @Operation(summary = "Situação de cada comunicação (PENDENTE/PUBLICADA, tentativas, último erro)")
    public List<PublicacaoResponse> listar(@RequestParam(required = false) String estado) {
        return consultar.publicacoes().stream()
                .filter(s -> estado == null || s.estado().name().equalsIgnoreCase(estado))
                .map(PublicacaoResponse::de).toList();
    }

    @PostMapping("/{planoId}/reenvio")
    @Operation(summary = "Recoloca a mensagem do plano aprovado como PENDENTE (o mesmo eventoId é enviado de novo)")
    public PublicacaoResponse reenviar(@PathVariable Long planoId) {
        return PublicacaoResponse.de(reenviar.reenviar(planoId));
    }
}
