# Sistema de Gestão de Planos de Voo — Parte 2 (microsserviços)

Evolução do monólito da Parte 1 em **quatro etapas**, cada uma marcada por uma **tag Git**:

| Tag | Estado |
|---|---|
| `parte-1` | Monólito em camadas entregue na Parte 1 |
| `etapa-1` | Gestão em **arquitetura hexagonal**, cadastro da rede como módulo isolado por porta, autenticação e propriedade dos planos |
| `etapa-2` | Eureka + API Gateway em volta do monólito |
| `etapa-3` | Cadastro de aeroportos e aerovias extraído para microsserviço (HTTP síncrono) |
| `etapa-4` | Registro de aprovações por RabbitMQ (outbox transacional, consumidor idempotente) |

> **Este commit corresponde à etapa 1.** Diagnóstico e alterações: [`docs/parte2/etapa1-diagnostico-e-preparacao.md`](docs/parte2/etapa1-diagnostico-e-preparacao.md).

## Executar (etapa 1)

```bash
docker compose up --build
```

- API e Swagger UI: http://localhost:8081/swagger-ui.html
- Usuários (HTTP Basic): `ana` / `ana123`, `bruno` / `bruno123`, `carla` / `carla123`
- Data de referência dos dados iniciais: **2027-01-15**

Recarregar os dados do zero: `docker compose down -v && docker compose up --build`.

## Testes

```bash
mvn test
```

Testes de domínio e de casos de uso (portas em memória) rodam sem Docker; o teste de integração usa
Testcontainers e exige Docker.
