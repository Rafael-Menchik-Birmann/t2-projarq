# Sistema de Gestão de Planos de Voo — Parte 2 (microsserviços)

Evolução do monólito da Parte 1 em **quatro etapas**, cada uma marcada por uma **tag Git**:

| Tag | Estado |
|---|---|
| `parte-1` | Monólito em camadas entregue na Parte 1 |
| `etapa-1` | Gestão em **arquitetura hexagonal**, cadastro da rede como módulo isolado por porta, autenticação e propriedade dos planos |
| `etapa-2` | Eureka + API Gateway em volta do monólito |
| `etapa-3` | Cadastro de aeroportos e aerovias extraído para microsserviço (HTTP síncrono) |
| `etapa-4` | Registro de aprovações por RabbitMQ (outbox transacional, consumidor idempotente) |

> **Este commit corresponde à etapa 3.** Documentação: [etapa 1](docs/parte2/etapa1-diagnostico-e-preparacao.md) · [etapa 2](docs/parte2/etapa2-gateway-e-descoberta.md) · [etapa 3](docs/parte2/etapa3-extracao-cadastro.md) · [contrato do cadastro](docs/contratos/cadastro-rede-http.md).

## Executar (etapa 3)

```bash
docker compose up --build
```

- Ponto de entrada (gateway): http://localhost:8080 — ex.: `curl -u ana:ana123 http://localhost:8080/api/planos`
- Swagger UI da gestão pelo gateway: http://localhost:8080/docs/gestao/swagger-ui.html
- Swagger UI do cadastro pelo gateway: http://localhost:8080/docs/cadastro/swagger-ui.html
- Painel do Eureka (gestao-planos, cadastro-rede e api-gateway registrados): http://localhost:8761
- Usuários (HTTP Basic): `ana` / `ana123`, `bruno` / `bruno123`, `carla` / `carla123`
- Data de referência dos dados iniciais: **2027-01-15**

Recarregar os dados do zero: `docker compose down -v && docker compose up --build`.

## Testes

```bash
mvn test
```

Testes de domínio e de casos de uso (portas em memória) rodam sem Docker; o teste de integração usa
Testcontainers e exige Docker.
