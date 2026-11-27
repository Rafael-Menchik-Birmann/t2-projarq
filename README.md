# Sistema de Gestão de Planos de Voo — Parte 2 (microsserviços)

Evolução do monólito da Parte 1 em **quatro etapas**, cada uma marcada por uma **tag Git**
(`git checkout etapa-N` mostra o estado daquela etapa; `git diff etapa-2 etapa-3` mostra o impacto de cada passo):

| Tag | Estado |
|---|---|
| `parte-1` | Monólito em camadas entregue na Parte 1 |
| `etapa-1` | Gestão em **arquitetura hexagonal**, cadastro da rede isolado por porta, autenticação e propriedade dos planos |
| `etapa-2` | Eureka + API Gateway em volta do monólito |
| `etapa-3` | Cadastro de aeroportos e aerovias extraído para microsserviço (HTTP síncrono, banco próprio) |
| `etapa-4` | Registro de aprovações por RabbitMQ (outbox transacional, consumidor idempotente) — **versão final** |

## Arquitetura (etapa 4)

![Contêineres](docs/c4/c4-2-containers.png)

| Aplicação | Porta (interna) | Responsabilidade | Banco |
|---|---|---|---|
| `api-gateway` | **8080** (publicada) | ponto único de entrada, rotas por nome lógico, circuit breaker | — |
| `eureka-server` | **8761** (publicada) | servidor de nomes | — |
| `gestao-planos` | 8081 | pilotos, aeronaves, planos, validação, aprovação, cancelamento, ocupação, reservas, propriedade; outbox | `postgres` / `gestao` |
| `cadastro-rede` | 8082 | aeroportos, vagas cadastradas, aerovias | `postgres-cadastro` / `cadastro` |
| `registro-aprovacoes` | 8083 | consumo das aprovações e histórico | `postgres-registro` / `registro` |
| `rabbitmq` | 5672, console **15672** (publicado) | exchange `planos.aprovacoes` → fila `registro.aprovacoes` (+ DLQ) | volume próprio |

Cada aplicação de negócio é **hexagonal** (`domain/model`, `domain/ports/in/usecases`, `domain/ports/out/repositories`,
`infra/adapters/in|out`, `infra/config`); nenhuma classe de `domain` importa Spring, JPA ou Jackson.

## Pré-requisitos

- Docker com Docker Compose v2 (para executar) — nada mais precisa estar instalado no host.
- Para compilar/testar fora do Docker: JDK 21 e Maven 3.9 (testes de integração usam Testcontainers → Docker).

## Executar

```bash
docker compose up --build -d          # 1ª vez: baixa imagens e compila (alguns minutos)
docker compose ps                     # aguarde todos "running"/"healthy"; ~1 min para registrarem no Eureka
```

Sequência de inicialização (garantida pelo `depends_on` do compose): bancos e RabbitMQ (com healthcheck) →
Eureka → gateway e aplicações. Cada aplicação cria o próprio esquema e a carga inicial com **Flyway** na primeira
subida; a topologia RabbitMQ é declarada pelas aplicações ao conectar. A gestão, ao iniciar, envia ao registro
(pelo outbox/RabbitMQ) os planos inicialmente aprovados — sem duplicar em reinicializações.

| O quê | Onde |
|---|---|
| API (sempre pelo gateway) | http://localhost:8080/api/... — ex.: `curl -u ana:ana123 http://localhost:8080/api/planos` |
| Swagger da gestão / cadastro / registro | http://localhost:8080/docs/gestao/swagger-ui.html · `/docs/cadastro/swagger-ui.html` · `/docs/registro/swagger-ui.html` |
| Painel do Eureka | http://localhost:8761 |
| Console do RabbitMQ | http://localhost:15672 (usuário `planos`, senha `planos`) |
| Usuários (HTTP Basic) | `ana`/`ana123`, `bruno`/`bruno123`, `carla`/`carla123` |
| Data de referência dos dados iniciais | **2027-01-15** (9 planos aprovados, ≥ 60% das aerovias ocupadas) |

Recarregar tudo do zero: `docker compose down -v && docker compose up --build -d`.
Portas diretas das aplicações (só diagnóstico): `docker compose -f docker-compose.yml -f docker-compose.portas-diretas.yml up -d`.

## Demonstração

Roteiro completo, na ordem dos 11 itens do enunciado: [`docs/parte2/roteiro-demonstracao-parte2.http`](docs/parte2/roteiro-demonstracao-parte2.http)
(VS Code + REST Client ou IntelliJ). Os passos de falha usam `docker compose stop|start <serviço>`.

## Testes

```bash
mvn test                      # todos os módulos
mvn -pl gestao-planos test    # um módulo
```

| Tipo | Exemplos | Precisa de Docker |
|---|---|---|
| Domínio e casos de uso com portas em memória | `ServicoAprovacaoTest`, `ValidadorDePlanoTest`, `ServicoPublicacaoDeAprovacoesTest`, `ServicoRegistroTest`, `ServicoRedeTest` | não |
| Adaptadores | `CadastroDaRedeHttpTest` (MockRestServiceServer), `TradutorDaMensagemTest` | não |
| Integração (Testcontainers) | `ApiIntegracaoTest`, `RetransmissorIntegracaoTest`, `CadastroApiIntegracaoTest`, `RegistroIntegracaoTest` | sim (ignorados sem Docker) |

## Documentação

| Documento | Conteúdo |
|---|---|
| [Etapa 1](docs/parte2/etapa1-diagnostico-e-preparacao.md) | diagnóstico dos acoplamentos, hexagonal, contratos preparados |
| [Etapa 2](docs/parte2/etapa2-gateway-e-descoberta.md) | gateway e Eureka |
| [Etapa 3](docs/parte2/etapa3-extracao-cadastro.md) | extração do cadastro, separação dos dados |
| [Etapa 4](docs/parte2/etapa4-registro-assincrono.md) | outbox, RabbitMQ, idempotência, recuperação de falhas, consistência eventual |
| [Decisões arquiteturais](docs/decisoes-arquiteturais.md) | Parte 1 + P2-D1 … P2-D10 |
| Contratos | [cadastro HTTP](docs/contratos/cadastro-rede-http.md) · [registro HTTP + operação](docs/contratos/registro-aprovacoes-http.md) · [mensagem "plano aprovado" v1](docs/contratos/mensagem-plano-aprovado.md) |
| C4 | [contexto](docs/c4/c4-1-contexto.png) · [contêineres](docs/c4/c4-2-containers.png) · [componentes da gestão](docs/c4/c4-3-componentes-gestao.png) · [componentes do registro e do cadastro](docs/c4/c4-3-componentes-registro-cadastro.png) |
| UML | [modelo de domínio (Parte 2)](docs/uml/parte2-modelo-dominio.png) · [sequência da aprovação com outbox](docs/uml/parte2-sequencia-aprovacao.png) · [casos de uso](docs/uml/casos-de-uso.png) · [estados do plano](docs/uml/estados-plano.png) |
| Parte 1 (histórico) | [`docs/parte1/`](docs/parte1) |
