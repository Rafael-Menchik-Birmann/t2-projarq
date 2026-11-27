# Etapa 2 — Gateway e servidor de nomes em volta do monólito

Os serviços de negócio continuam concentrados na aplicação `gestao-planos`. Foram acrescentados dois
componentes de infraestrutura, cada um com uma responsabilidade:

| Componente | Responsabilidade | NÃO faz |
|---|---|---|
| **Eureka** (`eureka-server`, porta 8761) | catálogo de instâncias: cada aplicação se registra e renova o registro a cada 5 s | não encaminha requisições nem mensagens |
| **API Gateway** (`api-gateway`, porta 8080) | ponto único de entrada; rotas explícitas; resolve `lb://<nome>` consultando o Eureka e balanceia entre as instâncias | não autentica nem guarda estado de negócio |

## Rotas (`api-gateway/.../RotasConfig.java`)

| Caminho externo | Destino (nome lógico) | Observação |
|---|---|---|
| `/api/planos/**`, `/api/pilotos/**`, `/api/aeronaves/**`, `/api/ocupacao/**` | `lb://gestao-planos` | mesmos caminhos da API anterior |
| `/api/aeroportos/**`, `/api/aerovias/**` | `lb://gestao-planos` | na etapa 3 passa a `lb://cadastro-rede` sem o cliente perceber |
| `/docs/gestao/**` | `lb://gestao-planos` | **adaptação de caminho**: `StripPrefix=2` (`/docs/gestao/swagger-ui.html` → `/swagger-ui.html`) |

O cliente da demonstração só conhece `http://localhost:8080`. Host e porta da gestão não aparecem em nenhuma configuração do cliente.

## Preservação das operações, erros e autenticação

O gateway repassa método, caminho, corpo e cabeçalhos (inclusive `Authorization`) sem alterá-los. Por isso:
- os códigos e corpos de erro da gestão (400, 401, 403, 404, 409, 422, 503) chegam iguais ao cliente;
- a autenticação HTTP Basic e a regra de propriedade dos planos continuam sendo aplicadas **pela gestão**.
  O gateway não é um novo provedor de identidade (não exigido).

## Destino indisponível

Cada rota tem um **circuit breaker** (Resilience4j). Se não houver instância registrada, a conexão for recusada
ou o tempo (15 s) se esgotar, o gateway responde:

```json
HTTP/1.1 503 Service Unavailable
Content-Type: application/problem+json

{ "title": "Serviço indisponível", "status": 503, "servico": "gestao-planos",
  "detail": "O serviço gestao-planos não está disponível no momento (...)" }
```

Para observar: `docker compose stop gestao-planos`, repetir uma requisição pelo gateway; `docker compose start gestao-planos`
e, após o registro no Eureka (até ~15 s), a rota volta a responder.

## Portas e organização do ambiente

| Serviço | Porta publicada no host | Acesso |
|---|---|---|
| api-gateway | **8080** | ponto de entrada da API |
| eureka-server | **8761** | painel com as instâncias registradas (demonstração) |
| gestao-planos | — | só pela rede interna do compose (`gestao-planos:8081`) |
| postgres | — | só pela rede interna |

O gateway não impede, por si só, acessos diretos: por isso as aplicações de negócio **não publicam portas**. Para
diagnóstico existe `docker-compose.portas-diretas.yml`, que publica a 8081 da gestão.

## Observar registro e descoberta

- Painel do Eureka: http://localhost:8761 (instâncias `GESTAO-PLANOS` e `API-GATEWAY`).
- Rotas carregadas no gateway: http://localhost:8080/actuator/gateway/routes
- Escalar a gestão e ver o balanceamento: `docker compose up -d --scale gestao-planos=2` (as duas instâncias aparecem no Eureka).
