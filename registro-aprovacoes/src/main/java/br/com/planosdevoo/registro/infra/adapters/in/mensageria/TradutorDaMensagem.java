package br.com.planosdevoo.registro.infra.adapters.in.mensageria;

import br.com.planosdevoo.registro.domain.model.ConteudoInvalidoException;
import br.com.planosdevoo.registro.domain.ports.in.usecases.RegistrarAprovacaoCommand;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Converte o corpo JSON da mensagem "plano aprovado" (contrato v1) no comando do caso de uso. Campos
 * desconhecidos são ignorados (evolução compatível); campos obrigatórios ausentes ou malformados tornam a
 * mensagem inválida. O JSON original é mantido como cópia integral no registro.
 */
@Component
public class TradutorDaMensagem {

    private final ObjectMapper json;

    public TradutorDaMensagem(ObjectMapper json) {
        this.json = json;
    }

    public RegistrarAprovacaoCommand paraComando(String corpo) {
        JsonNode raiz;
        try {
            raiz = json.readTree(corpo);
        } catch (Exception e) {
            throw new ConteudoInvalidoException("JSON inválido: " + e.getMessage());
        }
        if (raiz == null || !raiz.isObject()) {
            throw new ConteudoInvalidoException("o corpo da mensagem deve ser um objeto JSON");
        }
        try {
            JsonNode trechos = raiz.get("trechos");
            return new RegistrarAprovacaoCommand(
                    UUID.fromString(texto(raiz, "eventoId")),
                    Long.valueOf(texto(raiz, "planoId")),
                    Integer.parseInt(texto(raiz, "versaoContrato")),
                    Instant.parse(texto(raiz, "aprovadoEm")),
                    texto(raiz, "criador"),
                    opcional(raiz.get("piloto"), "nome"),
                    opcional(raiz.get("aeronave"), "prefixo"),
                    texto(raiz, "origem"),
                    texto(raiz, "destino"),
                    LocalDateTime.parse(texto(raiz, "partidaPrevista")),
                    raiz.hasNonNull("chegadaPrevista") ? LocalDateTime.parse(raiz.get("chegadaPrevista").asText()) : null,
                    trechos != null && trechos.isArray() ? trechos.size() : 0,
                    corpo);
        } catch (ConteudoInvalidoException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new ConteudoInvalidoException("campo malformado: " + e.getMessage());
        }
    }

    private static String texto(JsonNode no, String campo) {
        if (!no.hasNonNull(campo)) {
            throw new ConteudoInvalidoException("campo obrigatório ausente: " + campo);
        }
        return no.get(campo).asText();
    }

    private static String opcional(JsonNode no, String campo) {
        return no != null && no.hasNonNull(campo) ? no.get(campo).asText() : null;
    }
}
