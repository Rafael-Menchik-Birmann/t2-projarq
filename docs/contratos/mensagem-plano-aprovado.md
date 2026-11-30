# Contrato de mensagem — "plano aprovado" (versão 1)

| Item | Valor |
|---|---|
| Produtor | `gestao-planos` (somente quando uma aprovação é **efetivada**) |
| Consumidor | `registro-aprovacoes` |
| Exchange | `planos.aprovacoes` — tipo **topic**, **durável** (declarada pelo produtor e pelo consumidor) |
| Routing key | `plano.aprovado.v1` (a versão faz parte da rota: uma v2 pode conviver com a v1) |
| Fila | `registro.aprovacoes` — **durável**, `x-dead-letter-exchange = planos.aprovacoes.dlx`, `x-dead-letter-routing-key = registro.aprovacoes.dlq` (declarada pelo consumidor) |
| Fila de mensagens mortas | `registro.aprovacoes.dlq` (durável), ligada à exchange direta `planos.aprovacoes.dlx` |
| Entrega | mensagem **persistente** (`delivery_mode = 2`), `mandatory = true`, publisher confirms |
| Semântica | **pelo menos uma vez**; o consumidor é idempotente pelo `eventoId` |

## Propriedades AMQP

| Propriedade | Valor |
|---|---|
| `content_type` | `application/json` (UTF-8) |
| `message_id` | igual a `eventoId` |
| `type` | `PlanoAprovado` |
| `timestamp` | instante do envio (cada tentativa) |
| cabeçalho `versao-contrato` | `1` |
| cabeçalho `plano-id` | identificador do plano |

## Corpo (JSON)

| Campo | Tipo | Obrig. | Descrição |
|---|---|---|---|
| `versaoContrato` | inteiro | sim | `1` |
| `tipo` | texto | sim | `PlanoAprovado` |
| `eventoId` | UUID | sim | **estável por plano**: UUID v3 de `"plano-aprovado:<planoId>"`. Reenvios e a recuperação da carga inicial geram sempre o mesmo valor |
| `planoId` | inteiro | sim | identificador do plano na gestão |
| `aprovadoEm` | instante ISO-8601 (UTC) | sim | momento em que a aprovação foi efetivada |
| `criador` | texto | sim | login do criador do plano (sem senha ou credencial) |
| `piloto` | objeto | sim | `id`, `nome` |
| `aeronave` | objeto | sim | `prefixo`, `categoria` (`PASSAGEIROS`, `CARGA`, `PARTICULAR`), `velocidadeCruzeiroKmh`, `autonomiaKm`, `companhiaAerea`, `empresaManutencao`, `capacidadePassageiros`, `capacidadeCargaToneladas` (os específicos de outra categoria vêm `null`) |
| `origem`, `destino` | texto | sim | códigos dos aeroportos |
| `partidaPrevista` | data-hora local ISO-8601 | sim | |
| `chegadaPrevista` | data-hora local | sim | chegada calculada ao destino |
| `trechos` | lista (≥ 1) | sim | na ordem do percurso |
| `trechos[].ordem` | inteiro | | 1, 2, … |
| `trechos[].aerovia` | objeto | | `id`, `origem`, `destino`, `distanciaKm` (cópia do cadastro no momento da aprovação) |
| `trechos[].altitudePes` | inteiro | | |
| `trechos[].entradaPrevista`, `trechos[].chegadaPrevista` | data-hora local | | chegada calculada pela velocidade de cruzeiro |
| `trechos[].aoChegar` | `POUSO` ou `SOBREVOO` | | |
| `trechos[].vaga` | objeto ou `null` | | `aeroporto`, `numero` (só em pouso) |
| `trechos[].permanenciaMin` | inteiro ou `null` | | só em pouso |

### Exemplo

```json
{
  "versaoContrato": 1,
  "tipo": "PlanoAprovado",
  "eventoId": "6f1d3a52-6e8b-3c1e-9f3a-1b2c3d4e5f60",
  "planoId": 13,
  "aprovadoEm": "2026-12-01T15:00:00Z",
  "criador": "ana",
  "piloto": { "id": 1, "nome": "Ana Souza" },
  "aeronave": { "prefixo": "PR-GOA", "categoria": "PASSAGEIROS", "velocidadeCruzeiroKmh": 840.0, "autonomiaKm": 5400.0,
                "companhiaAerea": "GOL", "empresaManutencao": null, "capacidadePassageiros": 186, "capacidadeCargaToneladas": null },
  "origem": "POA", "destino": "CWB",
  "partidaPrevista": "2027-01-15T20:00:00", "chegadaPrevista": "2027-01-15T20:44:00",
  "trechos": [
    { "ordem": 1, "aerovia": { "id": "R1", "origem": "POA", "destino": "FLN", "distanciaKm": 363.0 }, "altitudePes": 30000,
      "entradaPrevista": "2027-01-15T20:00:00", "chegadaPrevista": "2027-01-15T20:26:00",
      "aoChegar": "SOBREVOO", "vaga": null, "permanenciaMin": null },
    { "ordem": 2, "aerovia": { "id": "R4", "origem": "FLN", "destino": "CWB", "distanciaKm": 245.0 }, "altitudePes": 30000,
      "entradaPrevista": "2027-01-15T20:26:00", "chegadaPrevista": "2027-01-15T20:44:00",
      "aoChegar": "POUSO", "vaga": { "aeroporto": "CWB", "numero": 7 }, "permanenciaMin": 30 }
  ]
}
```

(O mesmo exemplo é usado no teste `TradutorDaMensagemTest` do consumidor.)

## Regras de evolução

- Campos novos podem ser **acrescentados** na v1: o consumidor ignora campos desconhecidos.
- Remover/renomear campo ou mudar o significado exige **v2**, com nova routing key `plano.aprovado.v2`
  e cabeçalho `versao-contrato = 2`; o consumidor só aceita versões que conhece (as demais vão para a DLQ).

## Comportamento do consumidor

| Situação | Resultado |
|---|---|
| mensagem nova e válida | grava o registro (cópia integral do JSON) e **então** confirma (ack) |
| mesmo `eventoId`/`planoId` já registrado | confirma sem gravar (idempotência) |
| corpo fora do contrato (JSON inválido, versão desconhecida, campo obrigatório ausente) | não grava; depois das mesmas 5 tentativas, rejeita sem reenfileirar → **DLQ** |
| falha ao gravar (banco fora do ar etc.) | **sem ack**; até 5 tentativas (1 s, 2 s, 4 s, 8 s); depois → **DLQ** |
