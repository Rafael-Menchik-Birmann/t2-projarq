# Etapa 1 — Diagnóstico dos acoplamentos e preparação para a extração

Esta etapa analisa a implementação da Parte 1 e isola, por **interfaces e limites explícitos**, as
responsabilidades que serão distribuídas nas etapas seguintes. O sistema continua sendo **um único
executável** e todos os fluxos anteriores continuam funcionando.

A mesma etapa atende ao feedback recebido ("o código não era hexagonal"): a gestão foi reorganizada
em **arquitetura hexagonal completa** (detalhes em [`../decisoes-arquiteturais.md`](../decisoes-arquiteturais.md), decisão P2-D1).

---

## 1. Diagnóstico (código da Parte 1, tag `parte-1`)

### 1.1 Pontos que consultam aeroportos, vagas e aerovias

| Onde (Parte 1) | O que fazia |
|---|---|
| `aplicacao/ServicoPlanos.criar/alterarDados` | `RepositorioRede.aeroporto(codigo)` para origem e destino do plano |
| `aplicacao/ServicoPlanos.montarTrecho` | `RepositorioRede.aerovia(id)` e `RepositorioRede.vaga(aeroporto, numero)` |
| `aplicacao/ServicoOcupacao` | `RepositorioRede.aerovia/aeroporto/aerovias/aeroportos` para disponibilidade e panorama do dia |
| `dominio/ocupacao/ControleDeOcupacao.vagasDisponiveis` | navegava `Aeroporto.getVagas()` (entidade JPA do cadastro) |
| `dominio/planos/Trecho` | referência JPA `@ManyToOne Aerovia` e cálculo com `aerovia.getDistanciaKm()` |
| `dominio/planos/Pouso` | referência JPA `@ManyToOne Vaga` |
| `dominio/ocupacao/ReservaAerovia`, `ReservaVaga` | referências JPA `@ManyToOne Aerovia` e `@ManyToOne Vaga` |
| `dominio/validacao/ValidadorDePlano` | comparava objetos `Aeroporto` (`equals` por entidade) para continuidade e origem/destino |
| `aplicacao/ServicoRede` + `api/RedeController` | cadastro e consulta, no mesmo processo e nas mesmas transações da gestão |

### 1.2 Dependências de entidades, repositórios, tabelas e chaves estrangeiras

| Dependência | Tipo |
|---|---|
| `PlanoDeVoo.origem/destino` → `Aeroporto` | entidade JPA + FK `plano_de_voo_origem_codigo_fkey`, `plano_de_voo_destino_codigo_fkey` |
| `Trecho.aerovia` → `Aerovia` | entidade JPA + FK `trecho_aerovia_id_fkey` |
| `Pouso.vaga` → `Vaga` | entidade JPA + FK `passagem_aeroporto.vaga_id → vaga.id` |
| `ReservaAerovia.aerovia` → `Aerovia` | entidade JPA + FK `reserva_aerovia_id_fkey` |
| `ReservaVaga.vaga` → `Vaga` | entidade JPA + FK `reserva.vaga_id → vaga.id` + índice único `uk_reserva_vaga_slot (vaga_id, slot)` |
| `RepositorioRede` (porta) | usada por `ServicoPlanos` e `ServicoOcupacao` da gestão |
| Entidades do domínio = entidades JPA | o domínio importava `jakarta.persistence` e `org.hibernate` (17 classes) |
| Serviços de aplicação | `@Service`, `@Transactional`, `DataIntegrityViolationException` (Spring) |

### 1.3 Pontos em que uma aprovação é confirmada

Um único ponto: `ServicoAprovacao.aprovar`, depois de gravar as reservas e mudar a situação para
APROVADO, **na mesma transação**. Nenhum outro fluxo muda um plano para APROVADO.

### 1.4 Limites transacionais

| Operação | Limite (Parte 1) | O que precisa ser atômico |
|---|---|---|
| Aprovação | `@Transactional` em `ServicoAprovacao.aprovar` | bloqueio do plano + revalidação + INSERT das reservas + UPDATE da situação |
| Cancelamento | `@Transactional` em `ServicoAprovacao.cancelar` | UPDATE da situação + DELETE das reservas |
| Elaboração | `@Transactional` por método de `ServicoPlanos` | alterações do agregado PlanoDeVoo |

Consequência para a distribuição: **plano e reservas precisam ficar no mesmo serviço e no mesmo banco**
(a Parte 2 confirma isso). O cadastro da rede e o registro de aprovações ficam **fora** dessas transações.

### 1.5 Contratos necessários

| Contrato | Direção | Conteúdo mínimo |
|---|---|---|
| Consulta da rede aérea | gestão → cadastro | aeroporto por código (com vagas), aerovia por id, listas; distinguir "não existe" de "indisponível" |
| Comunicação de aprovação | gestão → registro | evento com identificador estável, plano, criador, piloto, aeronave, origem, destino, partida, trechos, pousos e vagas |

---

## 2. Alterações implementadas (tag `etapa-1`)

### 2.1 Gestão em arquitetura hexagonal

```
gestao/domain/model/...                 Java puro: entidades, VOs, serviços de domínio, eventos, exceções
gestao/domain/ports/in/usecases/...     19 interfaces de caso de uso + Commands + implementações (ServicoX)
gestao/domain/ports/out/repositories/   RepositorioPlanos, RepositorioReservas, RepositorioFrota,
                                        CadastroDaRede, PublicadorDeAprovacoes, UnidadeDeTrabalho
gestao/infra/adapters/in/rest/...       controllers, DTOs de request/response, mapeadores
gestao/infra/adapters/out/persistence/  entidades JPA próprias, mapeadores, Spring Data, adaptadores
gestao/infra/adapters/out/rede/         CadastroDaRedeLocal        (troca na etapa 3 → HTTP)
gestao/infra/adapters/out/mensageria/   PublicadorDeAprovacoesLog  (troca na etapa 4 → outbox + RabbitMQ)
gestao/infra/security/                  HTTP Basic + usuários
gestao/infra/config/                    injeção de dependências
```

Nenhuma classe de `gestao/domain` importa Spring, JPA, Hibernate, Jackson ou Swagger
(verificável com `grep -rE "import (jakarta|org.springframework|org.hibernate)" gestao-planos/src/main/java/br/com/planosdevoo/gestao/domain`).

### 2.2 Cadastro da rede como módulo separado (ainda no mesmo processo)

O pacote `br.com.planosdevoo.rede` é um **segundo hexágono** dentro do monólito, com domínio, casos de uso,
adaptadores REST e JPA próprios. A gestão **não importa nada dele no domínio**: o acesso é só pela porta
`CadastroDaRede`, implementada por `CadastroDaRedeLocal`, que chama as portas de entrada do módulo.
Na etapa 3 o pacote inteiro vira o microsserviço e só o adaptador muda.

### 2.3 Referências locais substituídas (migração `V4`)

| Antes | Depois |
|---|---|
| `plano_de_voo.origem_codigo/destino_codigo` com FK | mesmos códigos, **sem FK** |
| `trecho.aerovia_id` com FK | `aerovia_id` **sem FK** + cópia `aerovia_origem`, `aerovia_destino`, `distancia_km` |
| `passagem_aeroporto.vaga_id` → `vaga.id` | `vaga_aeroporto` + `vaga_numero` |
| `reserva.vaga_id` + índice `(vaga_id, slot)` | `vaga_aeroporto` + `vaga_numero` + índice `(vaga_aeroporto, vaga_numero, slot)` |
| `reserva.aerovia_id` com FK | `aerovia_id` **sem FK** (índice único mantido) |

A migração **preenche as novas colunas a partir das tabelas atuais** antes de remover as FKs: todos os
planos e as 35 reservas iniciais são preservados (conferido aplicando V1–V4 num PostgreSQL 16).

No domínio, `DadosDaAerovia`, `DadosDoAeroporto` e `VagaRef` (value objects) substituem as entidades do
cadastro. A **existência** de vagas e aerovias é do cadastro; a **ocupação** (reservas por slot) é da gestão.

### 2.4 Contratos preparados

- `CadastroDaRede`: `aeroporto(codigo)`, `aerovia(id)`, `aeroportos()`, `aerovias()`; inexistente →
  `Optional.empty()`; indisponível → `CadastroIndisponivelException` (HTTP 503).
- `PublicadorDeAprovacoes.registrar(AprovacaoEfetivada)`: chamado **dentro** da unidade de trabalho da
  aprovação, com o evento já montado no domínio e **identificador determinístico por plano**.
- `UnidadeDeTrabalho`: fronteira transacional explícita nos casos de uso (substitui `@Transactional`).

### 2.5 Autenticação e propriedade dos planos

HTTP Basic (usuários `ana`, `bruno`, `carla`; senha = login + `123`). Todo plano tem um **criador**; somente
ele altera, valida, aprova, abandona ou cancela (403 para os demais). Consultas: qualquer usuário autenticado.
O cadastro da rede é público.

## 3. Evidências de que os fluxos continuam funcionando

| Evidência | Onde |
|---|---|
| 46 testes de domínio e de casos de uso (portas em memória, sem Spring nem banco) | `gestao-planos/src/test/.../gestao/domain`, `.../rede` |
| Teste de integração com PostgreSQL real percorrendo o roteiro da Parte 1 + autenticação | `gestao-planos/src/test/.../gestao/infra/ApiIntegracaoTest` |
| Reservas iniciais = reservas recalculadas a partir dos planos aprovados | mesmo teste, método `dadosIniciais_...` |

## 4. O que ficou concentrado nos contratos (mudanças futuras)

| Etapa | Muda | Não muda |
|---|---|---|
| 3 | adaptador `CadastroDaRedeLocal` → `CadastroDaRedeHttp`; tabelas do cadastro saem do banco da gestão | domínio, casos de uso, REST da gestão |
| 4 | adaptador `PublicadorDeAprovacoesLog` → outbox + RabbitMQ | caso de uso de aprovação |
