# Decisões de projeto e arquitetura

Cada decisão registra o **contexto**, a **decisão adotada**, as **alternativas consideradas** e a
**justificativa**, relacionando-a aos requisitos do enunciado (seções citadas entre parênteses).

---

## D1 — Estilo arquitetural: monólito em camadas com domínio rico e portas de repositório

**Contexto.** Um único backend REST, uma equipe pequena, regras de negócio concentradas
(validação de percurso, regras por categoria, ocupação por slot) e operações que precisam ser
atômicas (aprovação e cancelamento — §7.2, §8.4).

**Decisão.** Um único contêiner Spring Boot organizado em quatro camadas:

| Camada | Pacote | Responsabilidade | Depende de |
|---|---|---|---|
| API | `api` | HTTP/JSON, validação sintática da entrada, códigos de status | aplicação |
| Aplicação | `aplicacao` | Um serviço por grupo de casos de uso; **define as transações**; converte domínio ↔ DTO | domínio |
| Domínio | `dominio` | Entidades, objetos de valor, serviços de domínio (`ValidadorDePlano`, `ControleDeOcupacao`), **portas** de repositório | — |
| Persistência | `persistencia` | Adaptadores que implementam as portas com Spring Data JPA | domínio |

As interfaces `RepositorioRede`, `RepositorioFrota`, `RepositorioPlanos` e `RepositorioReservas`
pertencem ao domínio; a persistência as implementa (inversão de dependência). Os serviços de
domínio são classes Java simples registradas como beans em `DominioConfig`.

**Alternativas.**
* *Camadas tradicionais com modelo anêmico* (regras em services, entidades só com getters/setters):
  mais simples, mas espalha regras como "só plano em edição pode ser alterado" e "chegada =
  entrada + duração" por vários serviços.
* *Hexagonal completa com modelo de persistência separado* (entidades JPA distintas + mapeadores):
  domínio 100% livre de framework, porém duplica cada classe e exige mapeamento manual —
  custo alto para o tamanho do sistema.
* *Microsserviços* (rede, frota, planos, ocupação): a aprovação precisaria de transação
  distribuída/saga para ser integral; complexidade sem benefício para o escopo.

**Justificativa.** Separa responsabilidades com clareza (§7.2), mantém as regras no domínio
(testadas sem Spring nem banco — "facilidade de verificar o comportamento"), e a transação
local do banco resolve a consistência da aprovação. As portas permitem trocar a tecnologia de
persistência sem tocar no domínio.

---

## D2 — Anotações JPA diretamente nas classes do domínio

**Decisão.** As entidades do domínio carregam anotações `jakarta.persistence` (mapeamento
declarativo), sem depender de Spring.

**Alternativas.** Modelo de persistência separado (ver D1); mapeamento por `orm.xml`.

**Justificativa.** Compromisso pragmático: as anotações não alteram o comportamento das classes
e evitam duplicação. O domínio continua testável com objetos simples (os testes de domínio
instanciam as entidades diretamente). Os construtores públicos validam invariantes; o construtor
vazio exigido pelo JPA é `protected`.

---

## D3 — Plano de voo como agregado; validação como serviço de domínio

**Decisão.** `PlanoDeVoo` é a raiz do agregado que contém os `Trecho`s (composição, ordem
explícita). Ele controla o ciclo de vida (`EM_EDICAO → APROVADO → CANCELADO`,
`EM_EDICAO → ABANDONADO`) e rejeita modificações fora de `EM_EDICAO` (§6.1, §6.8). A validação
completa fica no serviço de domínio `ValidadorDePlano`, pois depende da ocupação de recursos,
que está fora do agregado.

**Alternativas.** `PlanoDeVoo.validar()` recebendo o repositório de reservas (acopla a entidade à
persistência); validação dentro do serviço de aplicação (regras de negócio fora do domínio).

**Justificativa.** O validador é organizado nos mesmos três grupos do caso de uso "Validar plano"
(percurso e horários; aeronave e autonomia; disponibilidade) e **reúne todas as violações** — o
usuário vê de uma vez tudo o que precisa corrigir. Cada violação tem um **código estável**
(`HORARIO_INCOMPATIVEL`, `AUTONOMIA_INSUFICIENTE`...), útil para clientes e testes.

---

## D4 — Horário de entrada informado pelo usuário; chegada calculada; sem recálculo automático

**Contexto.** O enunciado (§4.1) diz que cada trecho informa o horário previsto de entrada e que
a chegada é determinada pelo sistema; a validação deve detectar "horários incompatíveis com a
duração calculada" (§6.2, §8.3). Na revisão do diagrama de casos de uso, o «include»
*Recalcular horários* foi removido.

**Decisão.** O usuário informa a entrada de cada trecho; o sistema calcula e persiste a chegada
(`entrada + distância / velocidade`). Ao trocar a aeronave (UC08), as chegadas são recalculadas
(a velocidade mudou), mas as **entradas informadas não são alteradas** — a validação aponta as
incompatibilidades. Para ajudar o usuário, cada trecho retornado pela API traz
`entradaEsperadaNaProxima` (chegada + permanência, se houver pouso).

**Alternativa.** Recalcular automaticamente as entradas em cascata a cada alteração: mais
cômodo, mas tornaria impossível a situação de "horário incompatível" exigida na demonstração e
mudaria horários que o usuário definiu.

---

## D5 — Precisão de minutos; duração arredondada para cima

**Decisão.** Todos os horários de plano têm precisão de minuto (segundos são rejeitados).
A duração de um trecho é `⌈distância × 60 / velocidade⌉` minutos, calculada em `BigDecimal`
(sem erros de ponto flutuante).

**Alternativas.** Duração exata em segundos (o usuário teria de informar entradas como
`10:26:13.5`); arredondamento para o minuto mais próximo (pode subestimar a ocupação).

**Justificativa.** Horários de plano de voo são naturalmente expressos em minutos; arredondar
para cima é conservador: nunca libera um slot que a aeronave ainda estaria usando.

---

## D6 — Ocupação: uma reserva por recurso e por slot, com exclusividade garantida pelo banco

**Contexto.** A ocupação é controlada em slots de 1 hora alinhados à hora cheia; qualquer uso
parcial ocupa o slot inteiro; uma mesma altitude de uma aerovia (ou uma vaga) não pode ser usada
por dois planos no mesmo slot (§5.1, §5.2).

**Decisão.** A tabela `reserva` tem uma linha por recurso e por slot (herança: `ReservaAerovia`,
`ReservaVaga`). Índices **únicos parciais** do PostgreSQL garantem a regra:
`(aerovia_id, altitude_pes, slot_inicio)` e `(vaga_id, slot_inicio)`. O cálculo dos slots é feito
pelos objetos de valor `IntervaloDeTempo` (semiaberto `[início, fim)`) e `SlotHorario`.

**Alternativas.**
* Reserva por intervalo contínuo (uma linha por uso) com *exclusion constraint* (`tsrange &&`):
  elegante, mas a regra do enunciado é por slot e não por sobreposição exata de intervalos
  (dois usos 10:05–10:20 e 10:40–10:55 conflitam).
* Verificar conflitos somente na aplicação: sujeito a condição de corrida entre duas aprovações
  simultâneas.

**Justificativa.** O modelo de dados espelha exatamente a regra de negócio, as consultas de
disponibilidade são simples (`slot_inicio IN (...)`) e a exclusividade vale mesmo sob concorrência.
Um mesmo recurso/slot usado duas vezes pelo próprio plano gera uma única reserva.

---

## D7 — Aprovação integral: transação única + bloqueio do plano + unicidade no banco

**Decisão.** `ServicoAprovacao.aprovar` executa em **uma transação**:
1. carrega o plano com `SELECT ... FOR UPDATE` (serializa operações sobre o mesmo plano);
2. revalida **todas** as regras com a ocupação **do momento** (§6.5);
3. grava todas as reservas (com `flush`, para que violações de unicidade apareçam ainda na transação);
4. muda a situação para `APROVADO`.

Qualquer falha lança exceção e provoca *rollback*: nenhuma reserva da tentativa permanece e o
plano continua `EM_EDICAO` (§5.4, §6.5). Regras violadas → **422** com a lista de violações;
recurso tomado por aprovação concorrente (detectado pelo índice único) → **409**. A
sequência está em `docs/uml/sequencia-aprovacao.png`.

**Alternativas.** Isolamento `SERIALIZABLE` (funciona, mas gera falhas de serialização difíceis
de explicar ao usuário); bloqueio da tabela de reservas (serializa todas as aprovações, inclusive
as que não competem pelos mesmos recursos); apenas *optimistic locking* no plano (não protege os
recursos compartilhados entre planos).

**Justificativa.** Atomicidade e isolamento garantidos pelo banco com o menor bloqueio possível.

O **cancelamento** segue o mesmo padrão (transação única: verifica `APROVADO` e partida futura,
remove as reservas do plano e muda para `CANCELADO`). As reservas são removidas (e não marcadas
como liberadas) porque, depois de canceladas, não têm efeito algum; o plano cancelado preserva
seu percurso e continua consultável.

---

## D8 — Categorias e regras de operação extensíveis (Strategy + herança)

**Contexto.** Novas categorias de aeronaves e novas regras de operação podem ser informadas pelo
professor, sem "modificações extensas" (§3).

**Decisão.** `Aeronave` é abstrata; cada categoria é uma subclasse que declara suas
`RegraOperacao` (interface Strategy). Regras atuais: `RegraAltitudesPermitidas` (particular),
`RegraAltitudeMinima` (passageiros), `RegraJanelaHoraria` (carga). O validador apenas percorre
`aeronave.regrasDeOperacao()`.

* **Nova regra:** uma nova classe que implementa `RegraOperacao` + incluí-la na lista da(s)
  categoria(s). O validador não muda.
* **Nova categoria:** uma subclasse de `Aeronave` (com `@DiscriminatorValue`), um record em
  `NovaAeronaveDTO` para o cadastro e, se houver atributos novos, uma migração Flyway que acrescenta
  colunas. Nenhum outro código muda.

**Alternativas.** Enum de categoria com `switch` no validador (cada nova categoria altera o
validador); regras configuráveis em tabela (flexível, mas exigiria uma linguagem de regras —
desproporcional ao escopo).

**Persistência das hierarquias.** `SINGLE_TABLE` para `Aeronave`, `PassagemAeroporto` e
`Reserva`: consultas polimórficas sem *joins* e esquema simples; o custo (colunas opcionais) é
pequeno nessas hierarquias.

---

## D9 — Rede aérea como dados; aerovias imutáveis

**Decisão.** Aeroportos, vagas e aerovias são apenas dados: incorporar novos não altera nenhuma
lógica (§2). A imutabilidade das aerovias é garantida em três níveis: a classe não tem métodos de
alteração e é `@Immutable` no Hibernate; a API não oferece PUT/DELETE (405); um gatilho no
banco rejeita `UPDATE`/`DELETE` na tabela `aerovia`. Cadastrar um identificador existente
retorna 409.

**Observação sobre o cadastro.** Na revisão do diagrama de casos de uso foi anotado que a malha
já é criada populada. A carga inicial de fato já contém toda a malha, mas os endpoints de
**cadastro** de aeroportos e aerovias foram mantidos porque o enunciado os exige
explicitamente (§2: "cadastrar novos aeroportos e aerovias"; §8.1) e porque é por eles que o
professor pode informar novos aeroportos e aerovias durante a apresentação.

---

## D10 — Carga inicial e esquema com Flyway; data de referência parametrizada

**Decisão.** O componente *CarregadorDeDadosIniciais* é implementado com **Flyway**: três
scripts SQL versionados criam o esquema e carregam malha, frota, pilotos, planos e reservas na
primeira inicialização (UC21, §8.2). O Hibernate apenas **valida** o mapeamento
(`ddl-auto: validate`). A data de referência é um *placeholder* (`${data_referencia}`,
padrão `2027-01-15`).

**Alternativas.** `ddl-auto=update` + `data.sql` (esquema implícito, sem versionamento);
carga via código Java no startup (reservas poderiam ser calculadas pelo próprio domínio, mas a
carga deixaria de ser declarativa e reproduzível por SQL).

**Justificativa.** Carga reproduzível a partir do repositório, executada uma única vez e
versionada. Para garantir que as reservas iniciais são **consequência** dos planos aprovados
(§8.2), o teste `ApiIntegracaoTest` recalcula, pelo domínio, as reservas de cada plano aprovado
e compara com o banco.

---

## D11 — Relógio injetável

**Decisão.** "Agora" vem de um `java.time.Clock` (bean). Por padrão é o relógio do sistema; a
propriedade `app.relogio.agora` (variável `AGORA`) o fixa.

**Justificativa.** Regras dependentes do tempo — plano aprovado com partida passada é voo
executado e não pode ser cancelado (§6.8); aprovação exige partida futura — ficam
determinísticas nos testes e simuláveis na apresentação.

---

## D12 — Desenho da API REST

* Recursos no plural (`/api/planos`, `/api/aerovias`...), trechos como sub-recurso ordenado
  (`/api/planos/{id}/trechos/{ordem}`).
* Mudanças de estado como sub-recursos de ação com `POST` (`/aprovacao`, `/cancelamento`,
  `/abandono`) — não são atualizações parciais arbitrárias do plano.
* **Validação via `GET /api/planos/{id}/validacao`**: é segura e idempotente (não altera estado
  nem reserva — §6.5).
* Erros no formato **RFC 7807** (`ProblemDetail`) com mapeamento consistente: 400 (entrada
  malformada), 404 (inexistente), 409 (conflito com o estado/recurso), 422 (regra violada).
* Documentação OpenAPI gerada pelo springdoc a partir do código (sempre coerente com a
  implementação), com exemplos nos DTOs.
* A consulta de reservas por plano (antigo UC20) foi retirada do escopo na revisão dos casos de
  uso; a ocupação pode ser verificada pelas consultas de disponibilidade e pelo panorama do dia
  (`GET /api/ocupacao?data=`).

---

## Rastreabilidade: requisitos de demonstração (§8.3) → como verificar

| Situação | Como demonstrar (data de referência 2027-01-15) |
|---|---|
| Ciclo completo | criar → incluir trechos → validar → aprovar (roteiro, passo 3) |
| Percurso inconsistente | R1 seguida de R6 (FLN ≠ CWB) → `PERCURSO_DESCONTINUO` |
| Horário incompatível | entrada do 2º trecho diferente da chegada calculada → `HORARIO_INCOMPATIVEL` |
| Restrição da aeronave | PP-JET a 30.000 pés; PR-LTM às 08:00 → `OPERACAO_NAO_PERMITIDA` |
| Autonomia insuficiente | PT-LEV em R2 (865 km > 765 km) → `AUTONOMIA_INSUFICIENTE` |
| Conflito em aerovia | R2/30000 às 08:30 (plano 1) → `ALTITUDE_INDISPONIVEL` |
| Vaga indisponível | FLN vaga 1 às 13:00 (plano 6) → `VAGA_INDISPONIVEL` |
| Validação não reserva | validar e consultar altitudes: continuam livres |
| Aprovação malsucedida sem reservas parciais / disponibilidade no momento | planos 11 e 12 |
| Cancelar aprovado futuro libera reservas | cancelar plano 1 e consultar R2 08h–10h |
| Aprovado já executado não cancela | cancelar plano 8 → 409 |
| Abandono | abandonar plano 12 (ou um novo) |
| Aprovados/cancelados/abandonados consultáveis | `GET /api/planos?situacao=...` |
| Somente em edição é modificável | alterar plano aprovado/abandonado → 409 |
