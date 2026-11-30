# Etapa 3 — Extração do cadastro de aeroportos e aerovias

O pacote `br.com.planosdevoo.rede`, isolado como segundo hexágono na etapa 1, virou o módulo Maven e
executável **`cadastro-rede`**, com **banco próprio** (servidor PostgreSQL `postgres-cadastro`, volume
`dados-cadastro`). A gestão passou a consultá-lo por **HTTP síncrono**, localizando-o pelo **Eureka**.

## 1. O que mudou e o que não mudou

| Mudou | Não mudou |
|---|---|
| novo módulo `cadastro-rede` (domínio, casos de uso, REST, JPA, Flyway próprios) | domínio e casos de uso da gestão |
| adaptador da gestão `CadastroDaRedeLocal` → **`CadastroDaRedeHttp`** (`infra/adapters/out/rede`) | porta `CadastroDaRede` |
| gateway: `/api/aeroportos/**` e `/api/aerovias/**` → `lb://cadastro-rede`; nova rota `/docs/cadastro/**` | caminhos externos usados pelos clientes |
| gestão: migração **V5** remove `aeroporto`, `vaga`, `aerovia` (e o gatilho de vagas) do banco da gestão | planos, trechos, reservas e aprovações existentes |
| compose: `postgres-cadastro` + `cadastro-rede` (sem porta publicada) | gateway (8080) e Eureka (8761) como únicas portas |

## 2. Separação dos dados

- **Cadastro** (banco `cadastro`): aeroportos, vagas (existência) e aerovias. Carga inicial em
  `cadastro-rede/.../db/migration/V2__malha_aerea_inicial.sql` — os mesmos 4 aeroportos, 198 vagas e
  8 aerovias da Parte 1; aplicada **uma única vez** pelo Flyway, então reinicializações não duplicam nem
  sobrescrevem dados.
- **Gestão** (banco `gestao`): planos (com **cópia** da aerovia em cada trecho: id, origem, destino,
  distância), pousos referenciando vagas por `(aeroporto, número)` e reservas por slot. Nenhuma FK aponta
  para o cadastro (removidas na V4; tabelas removidas na V5).
- A **ocupação** das vagas continua na gestão: o cadastro informa quais vagas existem, a gestão sabe quais
  estão reservadas em cada slot.

> Bancos de etapas anteriores: se alguém cadastrou aeroportos/aerovias extras no monólito, eles não migram
> automaticamente (a V5 os descarta); basta recadastrá-los pelo gateway. Os dados iniciais são idênticos.

## 3. Comunicação gestão → cadastro

- Cliente: `RestClient` com `@LoadBalanced` (Spring Cloud LoadBalancer + Eureka), URL base
  `http://cadastro-rede` (nome lógico, não endereço fixo).
- Timeouts: conexão 2 s, leitura 3 s.
- **Inexistente ≠ indisponível**: HTTP 404 → `Optional.empty()` (regra de negócio: plano inválido);
  qualquer outra falha → `CadastroIndisponivelException` → **503** `dependencia=cadastro-rede`. A validação
  e a aprovação **não concluem** com o cadastro indisponível — nada é reservado.
- Contrato completo: [`../contratos/cadastro-rede-http.md`](../contratos/cadastro-rede-http.md).

## 4. Demonstração

```bash
docker compose up --build -d
curl http://localhost:8080/api/aeroportos                       # atendido pelo cadastro-rede
curl "http://localhost:8080/api/aerovias?origem=POA"
curl http://localhost:8080/api/aeroportos/POA/vagas
curl -u ana:ana123 http://localhost:8080/api/planos/11/validacao   # gestão consulta o cadastro
docker compose stop cadastro-rede
curl -u ana:ana123 http://localhost:8080/api/planos/11/validacao   # 503, dependencia=cadastro-rede
curl -u ana:ana123 http://localhost:8080/api/planos/11             # leitura de plano continua (cópia)
docker compose start cadastro-rede
```

A validação é `GET` e só vale para plano `EM_EDICAO` do próprio criador: o plano 11 da carga inicial é da ana
e está em edição. Num plano já aprovado (ex.: o 1) a resposta seria 409, antes de qualquer consulta ao cadastro.

## 5. Testes

| Teste | O que cobre |
|---|---|
| `cadastro-rede/.../ServicoRedeTest` | regras do cadastro (sem Spring) |
| `cadastro-rede/.../CadastroApiIntegracaoTest` | carga inicial, filtros origem/destino, vagas, 404/409 (Testcontainers) |
| `gestao-planos/.../CadastroDaRedeHttpTest` | 200 → dados, 404 → vazio, 500/timeout → indisponível (`MockRestServiceServer`) |
| `gestao-planos/.../ApiIntegracaoTest` | fluxos da gestão com cadastro substituto e cenário de cadastro indisponível (503) |
