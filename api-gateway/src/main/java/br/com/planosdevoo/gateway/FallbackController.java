package br.com.planosdevoo.gateway;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Resposta do gateway quando o destino de uma rota não está disponível (nenhuma instância no Eureka,
 * conexão recusada ou tempo esgotado): 503 em formato RFC 7807, com o nome do serviço.
 */
@RestController
public class FallbackController {

    @RequestMapping("/fallback/{servico}")
    public ResponseEntity<ProblemDetail> indisponivel(@PathVariable String servico) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "O serviço " + servico + " não está disponível no momento (sem instância registrada no Eureka, "
                        + "conexão recusada ou tempo de resposta esgotado). Tente novamente em instantes.");
        p.setTitle("Serviço indisponível");
        p.setProperty("servico", servico);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(p);
    }
}
