# Contrato HTTP — microsserviço `cadastro-rede`

Nome lógico no Eureka: **`cadastro-rede`** · porta interna 8082 · acesso externo somente pelo gateway
(`http://localhost:8080`). Swagger pelo gateway: `http://localhost:8080/docs/cadastro/swagger-ui.html`.
Erros no formato RFC 7807 (`application/problem+json`). O cadastro não exige autenticação (dados públicos da malha).

## Consultas

| Método e caminho | Resposta 200 | Erros |
|---|---|---|
| `GET /api/aeroportos` | `[{"codigo":"POA","nome":"…","quantidadeVagas":41}, …]` | — |
| `GET /api/aeroportos/{codigo}` | `{"codigo":"POA","nome":"…","quantidadeVagas":41}` | **404** aeroporto inexistente |
| `GET /api/aeroportos/{codigo}/vagas` | `[{"aeroporto":"POA","numero":1,"identificador":"POA-01"}, …]` | **404** aeroporto inexistente |
| `GET /api/aerovias` | `[{"id":"R1","origem":"POA","destino":"FLN","distanciaKm":363.0}, …]` | — |
| `GET /api/aerovias?origem=POA` / `?destino=GRU` / `?origem=POA&destino=GRU` | lista filtrada (filtros opcionais e combináveis) | — |
| `GET /api/aerovias/{id}` | `{"id":"R1","origem":"POA","destino":"FLN","distanciaKm":363.0}` | **404** aerovia inexistente |

## Cadastro

| Método e caminho | Corpo | Resposta |
|---|---|---|
| `POST /api/aeroportos` | `{"codigo":"SDU","nome":"Santos Dumont","quantidadeVagas":20}` | **201** + `Location`; 400 dados inválidos; 409 código já existe |
| `POST /api/aerovias` | `{"id":"R9","origem":"GRU","destino":"SDU","distanciaKm":340}` | **201** + `Location`; 400; 404 aeroporto inexistente; 409 id já existe; 422 origem = destino |

Aerovias são unidirecionais e imutáveis (não há PUT/DELETE: planos aprovados guardam cópia dos dados).

## Como a gestão usa o contrato (`CadastroDaRedeHttp`)

| Situação | Comportamento na gestão |
|---|---|
| 200 | dados convertidos para `DadosDoAeroporto` / `DadosDaAerovia` (value objects do domínio) |
| **404** | `Optional.empty()` → violação de regra (`AEROPORTO_INEXISTENTE`, `AEROVIA_INEXISTENTE`, `VAGA_INEXISTENTE`) ou 404 na API da gestão |
| timeout (conexão 2 s, leitura 3 s), conexão recusada, 5xx, nenhuma instância no Eureka | `CadastroIndisponivelException` → **503** com `"dependencia":"cadastro-rede"`; a operação **não** é concluída (nada é gravado) |

Os timeouts são configuráveis: `CADASTRO_TIMEOUT_CONEXAO`, `CADASTRO_TIMEOUT_LEITURA`.
