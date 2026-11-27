# Sistema de Gestão de Planos de Voo — Backend

Backend em **Java 21 + Spring Boot 3.5 + PostgreSQL 16** para criação, validação, aprovação e
gerenciamento de planos de voo, com controle de ocupação de **altitudes nas aerovias** e de
**vagas nos aeroportos** em slots de 1 hora. Funcionalidades expostas por **API REST**
documentada em **OpenAPI (Swagger UI)**.

> **📅 DATA DE REFERÊNCIA: `2027-01-15`**
> É a data dos planos aprovados e das reservas da carga inicial. Use-a nas demonstrações de
> disponibilidade, conflito, aprovação e cancelamento. 7 das 8 aerovias (87,5%) têm ocupação
> nessa data; a R5 fica livre.

---

## 1. Como executar

### Opção A — tudo com Docker (recomendado; só exige Docker)

```bash
docker compose up --build
```

Sobe o PostgreSQL (`db`) e a aplicação (`app`). Na primeira inicialização o **Flyway** cria o
esquema e carrega os dados iniciais automaticamente.

### Opção B — banco no Docker, aplicação local (exige JDK 21 e Maven 3.9+)

```bash
docker compose up -d db           # só o PostgreSQL (porta 5432, usuário/senha: planos/planos)
mvn spring-boot:run               # ou: mvn package && java -jar target/planos-de-voo.jar
```

Para usar um PostgreSQL já instalado, crie o banco e informe a conexão:

```bash
createdb planosdevoo
DB_URL=jdbc:postgresql://localhost:5432/planosdevoo DB_USER=... DB_PASSWORD=... mvn spring-boot:run
```

### Acessar a API

| O quê | Endereço |
|---|---|
| Swagger UI (documentação interativa) | http://localhost:8080/swagger-ui.html |
| Especificação OpenAPI (JSON) | http://localhost:8080/v3/api-docs |
| Roteiro de demonstração (requisições prontas) | [`docs/roteiro-demonstracao.http`](docs/roteiro-demonstracao.http) |

### Recarregar os dados iniciais do zero

```bash
docker compose down -v      # remove o volume do banco
docker compose up --build   # o Flyway recria o esquema e a carga inicial
```

As alterações feitas pela API **persistem** entre reinicializações (volume `dados-planosdevoo`).

### Configurações (variáveis de ambiente)

| Variável | Padrão | Uso |
|---|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | `jdbc:postgresql://localhost:5432/planosdevoo`, `planos`, `planos` | Conexão com o banco |
| `DATA_REFERENCIA` | `2027-01-15` | Data dos planos/reservas iniciais (vale **antes** da 1ª carga do banco) |
| `AGORA` | *(vazio = relógio do sistema)* | Fixa o "agora" da aplicação, ex.: `2027-01-15T12:00:00` (simulações) |
| `PORT` | `8080` | Porta HTTP |

Horários são locais (America/Sao_Paulo), em ISO-8601 sem fuso, com precisão de minutos
(ex.: `2027-01-15T10:40:00`).

### Testes

```bash
mvn test
```

* **Testes de domínio** (`src/test/java/.../dominio`): regras de slots, aeronaves, autonomia,
  validação e ocupação, em memória, sem Spring nem banco.
* **Teste de integração** (`ApiIntegracaoTest`): sobe um PostgreSQL real via Testcontainers,
  aplica as migrações e percorre o roteiro de demonstração pela API; também confere que as
  reservas iniciais são exatamente as calculadas a partir dos planos aprovados.
  Requer Docker (sem Docker, é ignorado).

---

## 2. Dados iniciais

Carregados pelas migrações em `src/main/resources/db/migration`:

| Script | Conteúdo |
|---|---|
| `V1__esquema.sql` | Tabelas, índices únicos de ocupação por slot, gatilho de imutabilidade das aerovias |
| `V2__malha_aerea_frota_e_pilotos.sql` | 4 aeroportos (198 vagas), 8 aerovias, 6 pilotos, 7 aeronaves |
| `V3__planos_e_reservas_iniciais.sql` | 12 planos e as 35 reservas dos planos aprovados |

**Aeronaves**

| Prefixo | Categoria | Velocidade | Autonomia (limite 85%) | Observação |
|---|---|---|---|---|
| PP-JET | PARTICULAR | 780 km/h | 3600 km (3060) | só 25–27 mil pés |
| PT-LEV | PARTICULAR | 600 km/h | 900 km (765) | autonomia curta — não faz R2 (865 km) direto |
| PR-GOA | PASSAGEIROS | 840 km/h | 5400 km (4590) | ≥ 28 mil pés |
| PR-AZU | PASSAGEIROS | 830 km/h | 4800 km (4080) | ≥ 28 mil pés |
| PR-ATR | PASSAGEIROS | 510 km/h | 1500 km (1275) | ≥ 28 mil pés |
| PR-LTM | CARGA | 850 km/h | 6000 km (5100) | só 00:00–06:00 |
| PR-SID | CARGA | 790 km/h | 3800 km (3230) | só 00:00–06:00 |

**Pilotos:** 1 Ana Souza, 2 Bruno Lima, 3 Carla Mendes, 4 Diego Rocha, 5 Elisa Martins, 6 Felipe Costa.

**Planos** (D = data de referência)

| Id | Situação | Aeronave | Percurso | Recursos ocupados em D |
|---|---|---|---|---|
| 1 | APROVADO | PR-GOA | POA ─R2/30000─> GRU, partida 08:10, chegada 09:12, pouso vaga 10 por 60 min | R2/30000 08h–10h; GRU#10 09h–11h |
| 2 | APROVADO | PR-AZU | POA ─R1/32000─> FLN (sobrevoo) ─R4/32000─> CWB, 10:40–11:25, vaga 5 por 45 min | R1/32000 10h–12h; R4/32000 11h; CWB#5 11h–13h |
| 3 | APROVADO | PR-LTM | GRU ─R3/33000─> POA, 02:00–03:02, vaga 1 por 120 min | R3/33000 02h–04h; POA#1 03h–06h |
| 4 | APROVADO | PP-JET | FLN ─R4/26000─> CWB (pouso vaga 3, 30 min) ─R6/26000─> GRU (vaga 20, 60 min), 14:15–15:32 | R4/26000 14h; CWB#3 14h–16h; R6/26000 15h; GRU#20 15h–17h |
| 5 | APROVADO | PR-SID | GRU ─R7/29000─> CWB, 04:30–04:58, vaga 1 por 90 min | R7/29000 04h; CWB#1 04h–07h |
| 6 | APROVADO | PR-ATR | POA ─R1/29000─> FLN, 12:00–12:43, vaga 1 por 120 min | R1/29000 12h; FLN#1 12h–15h |
| 7 | APROVADO | PR-ATR | FLN ─R8/28000─> POA, 17:20–18:03, vaga 2 por 40 min | R8/28000 17h–19h; POA#2 18h |
| 8 | APROVADO (**executado**) | PR-GOA | POA → GRU em **2026-09-10** | partida já ocorreu: **não pode ser cancelado** |
| 9 | CANCELADO | PR-AZU | POA → FLN em D 16:00 | reservas já liberadas |
| 10 | ABANDONADO | PR-GOA | POA → CWB (percurso incompleto) | — |
| 11 | EM_EDICAO | PR-GOA | CWB ─R5/31000─> FLN, 19:10, vaga 5 por 60 min | válido |
| 12 | EM_EDICAO | PR-AZU | CWB ─R5/31000─> FLN, 19:40, vaga 6 por 30 min | válido, mas **conflita com o 11** (R5/31000 no slot 19h) |

Os planos 11 e 12 permitem demonstrar que a **aprovação considera a disponibilidade no momento**:
ambos validam com sucesso; aprovado o 11, a aprovação do 12 falha sem deixar reservas.

---

## 3. API REST (resumo)

| Método e caminho | Caso de uso |
|---|---|
| `GET /api/aeroportos`, `GET /api/aeroportos/{codigo}`, `POST /api/aeroportos` | UC01/02 |
| `GET /api/aerovias`, `GET /api/aerovias/{id}`, `POST /api/aerovias` (sem PUT/DELETE: imutáveis) | UC03/04 |
| `GET/POST /api/pilotos`, `GET /api/pilotos/{id}` | UC05 |
| `GET/POST /api/aeronaves`, `GET /api/aeronaves/{prefixo}` (POST com `categoria`) | UC06 |
| `POST /api/planos` | UC07 Criar plano |
| `PUT /api/planos/{id}` | UC08 Alterar dados |
| `POST /api/planos/{id}/trechos` | UC09 Incluir trecho |
| `PUT /api/planos/{id}/trechos/{ordem}`, `DELETE /api/planos/{id}/trechos/{ordem}` | UC10/11 |
| `POST /api/planos/{id}/abandono` | UC12 Abandonar |
| `GET /api/planos/{id}`, `GET /api/planos?situacao=APROVADO` | UC13/14 Consultar |
| `GET /api/ocupacao/aerovias/{id}/altitudes-disponiveis?inicio=&fim=` | UC15 |
| `GET /api/ocupacao/aeroportos/{codigo}/vagas-disponiveis?inicio=&fim=` | UC16 |
| `GET /api/ocupacao?data=2027-01-15` | Panorama de ocupação do dia (apoio) |
| `GET /api/planos/{id}/validacao` | UC17 Validar (não altera, não reserva) |
| `POST /api/planos/{id}/aprovacao` | UC18 Aprovar (integral) |
| `POST /api/planos/{id}/cancelamento` | UC19 Cancelar aprovado futuro |

Exemplo de trecho:

```json
{
  "aerovia": "R4",
  "altitudePes": 30000,
  "entradaPrevista": "2027-01-15T20:26:00",
  "aoChegar": { "tipo": "POUSO", "vaga": 7, "permanenciaMin": 30 }
}
```

`aoChegar.tipo` é `SOBREVOO` (sem vaga/permanência) ou `POUSO` (vaga no aeroporto de destino da
aerovia + permanência em minutos). A **chegada é calculada** pelo sistema
(distância ÷ velocidade, arredondada para cima ao minuto) e a resposta informa também
`entradaEsperadaNaProxima` (chegada + permanência), útil para montar o trecho seguinte.

**Respostas de erro** (RFC 7807, `application/problem+json`):

| Código | Quando |
|---|---|
| 400 | JSON malformado, campo obrigatório ausente, parâmetro inválido |
| 404 | Plano, aeronave, piloto, aeroporto ou aerovia inexistente |
| 409 | Operação incompatível com a situação (alterar plano aprovado, cancelar voo executado...), identificador duplicado, conflito de reserva concorrente |
| 422 | Regra de negócio violada; na aprovação recusada traz `validacao.violacoes` com todas as regras violadas |

Códigos de violação na validação: `SEM_TRECHOS`, `ORIGEM_INCOERENTE`, `DESTINO_INCOERENTE`,
`PERCURSO_DESCONTINUO`, `POUSO_FINAL_OBRIGATORIO`, `PARTIDA_NO_PASSADO`,
`ENTRADA_DIFERENTE_DA_PARTIDA`, `HORARIO_INCOMPATIVEL`, `LIMITE_DIARIO`,
`OPERACAO_NAO_PERMITIDA`, `AUTONOMIA_INSUFICIENTE`, `ALTITUDE_INDISPONIVEL`, `VAGA_INDISPONIVEL`.

---

## 4. Arquitetura e documentação

Estilo: **monólito em camadas com domínio rico** (API → aplicação → domínio ← persistência),
com os repositórios definidos como portas do domínio e implementados sobre Spring Data JPA.

| Documento | Arquivo |
|---|---|
| Decisões de projeto e arquitetura (com alternativas e justificativas) | [`docs/decisoes-arquiteturais.md`](docs/decisoes-arquiteturais.md) |
| C4 nível 1 — Contexto | [`docs/c4/c4-1-contexto.png`](docs/c4/c4-1-contexto.png) (`.puml`) |
| C4 nível 2 — Contêineres | [`docs/c4/c4-2-containers.png`](docs/c4/c4-2-containers.png) (`.puml`) |
| C4 nível 3 — Componentes | [`docs/c4/c4-3-componentes.png`](docs/c4/c4-3-componentes.png) (`.puml`) |
| Modelo de domínio (UML) | [`docs/uml/modelo-dominio.png`](docs/uml/modelo-dominio.png) |
| Complemento: regras de operação, validação e portas | [`docs/uml/modelo-dominio-complemento.png`](docs/uml/modelo-dominio-complemento.png) |
| Ciclo de vida do plano (estados) | [`docs/uml/estados-plano.png`](docs/uml/estados-plano.png) |
| Sequência da aprovação integral | [`docs/uml/sequencia-aprovacao.png`](docs/uml/sequencia-aprovacao.png) |
| Casos de uso | [`docs/uml/casos-de-uso.png`](docs/uml/casos-de-uso.png) |

Os `.puml` são fontes PlantUML (C4-PlantUML); para regenerar as imagens:
`java -jar plantuml.jar -tpng docs/c4/*.puml docs/uml/*.puml`.

### Estrutura do código

```
src/main/java/br/com/planosdevoo
├── api/            Controllers REST + tratamento de erros (RFC 7807)
├── aplicacao/      Serviços de aplicação (casos de uso, transações) e DTOs
├── dominio/
│   ├── rede/       Aeroporto, Vaga, Aerovia (imutável), Altitude, RepositorioRede (porta)
│   ├── frota/      Piloto, Aeronave e subclasses, regras/ (RegraOperacao — Strategy)
│   ├── planos/     PlanoDeVoo (agregado), Trecho, Sobrevoo, Pouso, SituacaoPlano
│   ├── ocupacao/   Reserva(Aerovia|Vaga), ControleDeOcupacao (serviço de domínio)
│   ├── validacao/  ValidadorDePlano (serviço de domínio), ResultadoValidacao, Violacao
│   └── tempo/      SlotHorario, IntervaloDeTempo
├── persistencia/   Adaptadores JPA das portas + interfaces Spring Data
└── config/         Beans de domínio, relógio, OpenAPI
src/main/resources/db/migration   Flyway: esquema + dados iniciais
```
