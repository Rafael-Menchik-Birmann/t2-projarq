# Contrato HTTP — microsserviço `registro-aprovacoes`

Nome lógico no Eureka: **`registro-aprovacoes`** · porta interna 8083 · acesso pelo gateway
(`http://localhost:8080`). Swagger: `http://localhost:8080/docs/registro/swagger-ui.html`. Somente leitura;
os registros são criados exclusivamente pelo consumo das mensagens.

| Método e caminho | Resposta |
|---|---|
| `GET /api/registros` | **200** lista de resumos (um por plano aprovado), ordenada por `planoId` |
| `GET /api/registros/{planoId}` | **200** `{"registro": {resumo}, "conteudo": {mensagem original}}`; **404** se ainda não há registro (aprovação inexistente ou ainda não consumida — consistência eventual) |

Resumo: `planoId`, `eventoId`, `versaoContrato`, `aprovadoEm`, `recebidoEm`, `criador`, `piloto`, `aeronave`,
`origem`, `destino`, `partidaPrevista`, `chegadaPrevista`, `quantidadeTrechos`.

Pelo gateway, com o serviço fora do ar: **503** (`fallback` do circuit breaker, `"servico":"registro-aprovacoes"`).

# Endpoints operacionais da gestão (outbox)

| Método e caminho | Resposta |
|---|---|
| `GET /api/operacao/publicacoes[?estado=PENDENTE\|PUBLICADA]` | situação de cada comunicação: `eventoId`, `planoId`, `estado`, `tentativas`, `reenvios`, `ultimoErro`, `registradaEm`, `publicadaEm` |
| `POST /api/operacao/publicacoes/{planoId}/reenvio` | recoloca a mensagem do plano como PENDENTE (mesmo `eventoId`, `publicadaEm` vazio até o broker confirmar o novo envio), inclusive se já estava PUBLICADA; **409** se o plano nunca foi aprovado; **404** se não existe |

Exigem autenticação HTTP Basic (qualquer usuário). `PUBLICADA` significa confirmada pelo broker — não que o
registro já gravou; isso se verifica em `GET /api/registros/{planoId}`.
