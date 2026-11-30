# Decisões de projeto e arquitetura

> **Parte 2 (microsserviços):** as decisões novas estão no fim deste documento, a partir de **P2-D1**.
> As decisões D1–D12 da Parte 1 continuam valendo, exceto onde uma decisão P2 diz que as substitui.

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
sequência está em `docs/parte1/sequencia-aprovacao-parte1.png` (Parte 1) e `docs/uml/parte2-sequencia-aprovacao.png` (Parte 2, com outbox e RabbitMQ).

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


---

# Parte 2 — evolução para microsserviços

## P2-D1 — Gestão em arquitetura hexagonal completa (substitui D1 e D2)

**Contexto.** O feedback da Parte 1 apontou que o código não era hexagonal: as entidades do domínio eram
entidades JPA, os serviços de aplicação usavam `@Service`/`@Transactional` e os controllers dependiam de
classes concretas. A Parte 2 exige isolar responsabilidades por interfaces para trocar tecnologias.

**Decisão.** Estrutura `domain` / `infra` com portas explícitas:
`domain.model` (Java puro), `domain.ports.in.usecases` (uma interface por caso de uso, Commands e as
implementações `ServicoX`), `domain.ports.out.repositories` (persistência, cadastro da rede, publicação,
unidade de trabalho); `infra.adapters.in.rest`, `infra.adapters.out.*` e `infra.config`. Entidades JPA
próprias com mapeadores; DTOs de request/response na borda HTTP.

**Alternativas.** Manter as camadas da Parte 1 (o enunciado da Parte 2 permite), aplicando portas só nos
pontos de extração. Rejeitada: o feedback pedia hexagonal e as portas de saída são exatamente os pontos que
as etapas 3 e 4 trocam.

**Custo assumido.** Mais classes (entidades JPA + mapeadores + DTOs). Uma nova categoria de aeronave agora
exige também um caso no `FrotaMapper` e um subtipo no `NovaAeronaveRequest`.

## P2-D2 — Fronteira transacional como porta (`UnidadeDeTrabalho`)

**Decisão.** Os casos de uso chamam `unidadeDeTrabalho.executar(() -> ...)`; a infraestrutura implementa com
`TransactionTemplate`. A aprovação continua integral: bloqueio, revalidação, reservas, situação e registro da
intenção de publicar ficam na **mesma** unidade.

**Alternativa.** Proxy transacional configurado em `infra.config` em volta das interfaces de caso de uso.
Rejeitada: a fronteira ficaria invisível no código do caso de uso, e o outbox (etapa 4) depende de saber
exatamente o que está dentro dela.

## P2-D3 — Cadastro da rede atrás da porta `CadastroDaRede`, com cópia dos dados usados

**Decisão.** A gestão não tem entidades nem FKs do cadastro. Guarda identificadores (código do aeroporto, id
da aerovia, aeroporto + número da vaga) e, em cada trecho, uma **cópia** de origem, destino e distância da
aerovia usada. A migração V4 preencheu essas colunas a partir das tabelas antigas antes de remover as FKs.

**Por que copiar.** Aerovias são imutáveis; o plano precisa calcular horários e ser lido mesmo com o cadastro
fora do ar; e o registro histórico da aprovação precisa dos dados do momento. A validação e a aprovação, porém,
**conferem** os dados atuais no cadastro (aerovia existe e é igual à cópia; vaga existe) — e não concluem se o
cadastro estiver indisponível.

**Alternativa.** Guardar só o id e consultar o cadastro a cada leitura. Rejeitada: toda consulta de plano
passaria a depender do outro serviço.

## P2-D4 — Autenticação HTTP Basic e propriedade dos planos

**Decisão.** Spring Security com HTTP Basic, usuários na tabela `usuario` (senha com hash bcrypt). O plano
guarda o `criador`; a regra "somente o criador opera sobre o plano" é **de domínio** (`PlanoDeVoo.exigirCriador`,
HTTP 403), não de configuração. Consultas: qualquer usuário autenticado. Cadastro da rede: público.

**Alternativas.** OAuth2/JWT com provedor de identidade (fora do escopo — o enunciado não exige novo provedor);
autorização por anotação no controller (espalharia a regra pela borda).

## P2-D5 — Gateway com rotas explícitas em código e circuit breaker; Eureka separado

**Decisão.** Spring Cloud Gateway (WebFlux) com rotas declaradas em `RotasConfig` (Java), destinos sempre por
nome lógico `lb://<serviço>` resolvido pelo Eureka. Cada rota tem circuit breaker com fallback 503 (RFC 7807).
Só o gateway (8080) e o painel do Eureka (8761) publicam portas.

**Alternativas.** Rotas em `application.yml` (equivalentes; o prefixo de propriedades mudou entre versões do
Spring Cloud Gateway, e o código Java é verificado pelo compilador); rotas descobertas automaticamente
(`discovery.locator`), que exporiam todo serviço registrado sem controle dos caminhos.

**Consequência.** O gateway não autentica: a gestão continua aplicando HTTP Basic e a regra de propriedade,
e o gateway apenas repassa o cabeçalho `Authorization`.

## P2-D6 — Cadastro da rede por HTTP síncrono, com timeouts e distinção 404 × indisponível

**Decisão.** A gestão consulta o `cadastro-rede` por REST síncrono (`RestClient` + `@LoadBalanced`, nome
lógico resolvido pelo Eureka), com timeouts curtos (2 s conexão / 3 s leitura). 404 significa "não existe"
(regra de negócio); qualquer outra falha significa "indisponível" (503) e interrompe validação e aprovação.
Banco próprio em servidor PostgreSQL separado; carga inicial por Flyway.

**Por quê.** Validar e aprovar exigem resposta imediata sobre a existência de aeroportos, vagas e aerovias;
aprovar com dados não conferidos violaria as regras. Por isso **não** há fallback com dados antigos para
essas operações. Leituras de planos não dependem do cadastro (cópia dos dados da aerovia no trecho, P2-D3).

**Alternativas.** Réplica local do cadastro alimentada por eventos (mais disponibilidade, porém
consistência eventual e mais infraestrutura, desnecessária para dados que quase não mudam); Feign
(equivalente, mais uma dependência); mesmo servidor de banco com esquemas distintos (rejeitado para deixar
explícito que não há acesso direto ao banco do outro serviço).

## P2-D7 — Outbox transacional com retransmissor e publisher confirms

**Decisão.** A aprovação grava, na mesma transação, uma linha em `outbox_aprovacao` com a mensagem já
serializada. Um retransmissor agendado publica as linhas pendentes no RabbitMQ (mensagem persistente,
`mandatory`, publisher confirms correlacionados) e só as marca PUBLICADA após ack sem devolução; falhas ficam
registradas (`tentativas`, `ultimo_erro`) com retentativa em espera crescente.

**Por quê.** Publicar direto no RabbitMQ dentro do caso de uso criaria duas janelas de inconsistência:
aprovação confirmada e mensagem perdida (broker fora, queda da aplicação) ou mensagem enviada para aprovação
desfeita. O outbox preserva a intenção de envio com a atomicidade local do PostgreSQL, sem transação
distribuída. O custo é a entrega "pelo menos uma vez" e o atraso de até um ciclo do retransmissor —
aceitos pelo enunciado (consistência eventual) e resolvidos pela idempotência do consumidor.

**Alternativas.** Publicar após o commit (`afterCommit`): perde a mensagem se a aplicação cair entre o commit
e o envio. CDC (Debezium) lendo o WAL: robusto, mas exige mais infraestrutura. Transação XA: o RabbitMQ não a
suporta de forma prática.

## P2-D8 — Identificador do evento determinístico por plano

**Decisão.** `eventoId = UUID v3("plano-aprovado:<planoId>")`, porque um plano é aprovado no máximo uma vez.

**Por quê.** Torna idempotentes, com uma só chave, a gravação no outbox (`ON CONFLICT DO NOTHING`), a
recuperação dos planos inicialmente aprovados a cada inicialização e o consumo (únicos por `evento_id` e
`plano_id`). Um UUID aleatório exigiria guardar em algum lugar "já gerei o evento deste plano".

## P2-D9 — Consumidor: ack após gravar, retentativa limitada e DLQ

**Decisão.** Listener Spring AMQP em modo AUTO (ack quando o método retorna, depois do commit), 5 tentativas
com espera crescente para falhas de gravação, mensagens rejeitadas sem reenfileirar indo para a DLQ declarada
pelo próprio consumidor. Mensagens fora do contrato também terminam na DLQ, sem gerar registro, mas só depois
das mesmas 5 tentativas (~15 s): o retry do Spring AMQP configurado pelo Spring Boot retenta qualquer exceção,
inclusive a `AmqpRejectAndDontRequeueException` lançada pelo consumidor.

**Por quê.** Nunca confirmar uma mensagem não gravada, sem deixar uma mensagem envenenada bloqueando a fila
para sempre. A DLQ dá diagnóstico observável; a recuperação é o reenvio pelo outbox (idempotente) ou mover
as mensagens no console.

**Alternativas.** Ack manual (mesmo efeito, mais código); requeue infinito (bloqueia a fila com mensagem
inválida).

**Melhoria possível.** Classificar as exceções do retry (`RabbitRetryTemplateCustomizer` com um
`SimpleRetryPolicy` que examine as causas e não retente `AmqpRejectAndDontRequeueException`), para que a
mensagem fora do contrato vá à DLQ na primeira tentativa. O atraso atual não afeta a corretude: a mensagem
inválida nunca é confirmada nem registrada.

## P2-D10 — Propriedade dos dados e da topologia

| Serviço | Dono de | Não acessa |
|---|---|---|
| gestao-planos | usuários, pilotos, aeronaves, planos, reservas, outbox; exchange `planos.aprovacoes` | bancos do cadastro e do registro |
| cadastro-rede | aeroportos, vagas (existência), aerovias | — |
| registro-aprovacoes | registros históricos; fila `registro.aprovacoes`, DLX e DLQ | gestão e cadastro (a cópia da mensagem basta) |

Cada serviço tem servidor PostgreSQL próprio no compose. A exchange é declarada pelos dois lados (declaração
idempotente) para que qualquer um possa subir primeiro; a fila é do consumidor. Se o produtor publicar antes da
fila existir, a mensagem é devolvida (`mandatory`) e permanece PENDENTE — não se perde.

**Registro sem autenticação.** As consultas do registro são somente leitura e não contêm credenciais;
mantê-las públicas evita replicar a base de usuários da gestão. Em produção, a autenticação ficaria no gateway
(fora do escopo).
