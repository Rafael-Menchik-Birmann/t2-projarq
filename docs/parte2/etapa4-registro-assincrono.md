# Etapa 4 — Registro assíncrono das aprovações (RabbitMQ)

## 1. Visão geral

```
POST /aprovacao ─► gestao-planos ── uma transação ──► reservas + APROVADO + outbox_aprovacao (PENDENTE)
                                                         │
                     RetransmissorDoOutbox (a cada 2 s) ◄┘  publish persistente + confirm + mandatory
                                                         ▼
                     RabbitMQ: planos.aprovacoes ─(plano.aprovado.v1)─► registro.aprovacoes ──(falha definitiva)──► DLQ
                                                         ▼
                     registro-aprovacoes: grava (idempotente) ──► ack ──► GET /api/registros/{planoId}
```

| Componente | Onde |
|---|---|
| Porta de saída (domínio) | `gestao/domain/ports/out/repositories/PublicadorDeAprovacoes` — inalterada no caso de uso de aprovação |
| Outbox transacional | `gestao/infra/adapters/out/mensageria/PublicadorDeAprovacoesOutbox` + migração `V6__outbox_de_aprovacoes.sql` |
| Retransmissor | `gestao/infra/adapters/out/mensageria/RetransmissorDoOutbox` |
| Contrato da mensagem | `MensagemPlanoAprovadoV1` · [`../contratos/mensagem-plano-aprovado.md`](../contratos/mensagem-plano-aprovado.md) |
| Carga inicial pelo fluxo de mensagens | caso de uso `PublicarAprovacoesExistentesUseCase` acionado por `ComunicacaoDasAprovacoesNaInicializacao` |
| Diagnóstico e reenvio | `GET /api/operacao/publicacoes`, `POST /api/operacao/publicacoes/{planoId}/reenvio` |
| Consumidor | `registro-aprovacoes`: `ConsumidorDeAprovacoes` → `ServicoRegistro` → `registro_aprovacao` |
| Topologia | `TopologiaRabbitConfig` (consumidor) e `MensageriaConfig` (produtor), declaradas a cada conexão |
| Consulta | `GET /api/registros`, `GET /api/registros/{planoId}` · [`../contratos/registro-aprovacoes-http.md`](../contratos/registro-aprovacoes-http.md) |

## 2. Somente aprovação efetivada gera mensagem

`ServicoAprovacao.aprovar` chama `publicador.registrar(AprovacaoEfetivada.de(plano))` **como último passo da
unidade de trabalho**, depois de gravar reservas e situação. Se qualquer passo falhar (regra violada, conflito
concorrente, cadastro indisponível), a transação é desfeita **inclusive a linha do outbox**. Validar, criar,
editar ou tentar aprovar sem sucesso nunca grava no outbox (`ApiIntegracaoTest` confere linha a linha).

## 3. Publicação recuperável — outbox transacional

- A intenção de envio é **uma linha no mesmo banco e na mesma transação** da aprovação: ou ambas existem,
  ou nenhuma. Não há transação distribuída com o RabbitMQ.
- O `RetransmissorDoOutbox` lê as linhas `PENDENTE` (`FOR UPDATE SKIP LOCKED`, seguro com várias instâncias),
  publica e **só marca `PUBLICADA` com publisher confirm positivo e sem devolução** (`mandatory`).
  Broker fora do ar, timeout do confirm (5 s), nack ou mensagem sem fila → continua `PENDENTE`,
  `tentativas++`, `ultimo_erro` preenchido, nova tentativa em 2, 4, 8, 15, 15… s.
- Queda da gestão: a linha está no banco; o retransmissor retoma ao reiniciar.
- Queda entre "publicou" e "marcou PUBLICADA": a mensagem é reenviada (**pelo menos uma vez**) — o consumidor
  descarta a duplicata.

## 4. Consumidor confiável e idempotente

- Fila e mensagens **duráveis/persistentes**; volume `dados-rabbitmq` com nome de nó fixo — as mensagens
  sobrevivem à reinicialização do broker.
- **ack só depois de gravar**: modo AUTO do Spring AMQP — o ack é enviado quando o listener retorna, e ele só
  retorna depois do commit da transação do registro.
- Idempotência em duas camadas: verificação por `eventoId`/`planoId` e restrições únicas no banco (entrega
  concorrente → `RegistroDuplicadoException` → tratada como "já registrado").
- Falha de gravação: sem ack, 5 tentativas com espera crescente (1, 2, 4, 8 s), depois DLQ. Mensagem fora do
  contrato: também vai para a DLQ sem gerar registro, depois das mesmas tentativas (~15 s), porque o retry do
  listener não distingue o tipo de falha.

## 5. Planos inicialmente aprovados

Não há `INSERT` no banco do registro. Na inicialização, a gestão executa `PublicarAprovacoesExistentes`, que
gera o mesmo evento do fluxo normal para cada plano APROVADO ou CANCELADO e o registra no outbox com
`ON CONFLICT (evento_id) DO NOTHING`. Como o `eventoId` é determinístico (`UUID v3("plano-aprovado:<id>")`),
cada reinicialização encontra as linhas já existentes e não cria nada novo. Resultado esperado num ambiente
recém-criado: **9 registros** (planos 1–9) em `GET /api/registros` poucos segundos após a subida.

## 6. Consistência eventual

A aprovação responde 200 assim que a transação local é confirmada; o registro aparece depois (normalmente em
≈ 2 s; enquanto o consumidor ou o broker estiverem fora, até a retomada). Durante esse intervalo
`GET /api/registros/{planoId}` devolve 404 e `GET /api/operacao/publicacoes` mostra o estado do envio.
O cancelamento posterior **não** altera o registro: ele é o histórico da aprovação.

## 7. Diagnóstico e recuperação

| Falha | Como se observa | Recuperação |
|---|---|---|
| Broker indisponível | `GET /api/operacao/publicacoes?estado=PENDENTE` (tentativas, `ultimoErro`); log WARN "Publicação NÃO confirmada" | automática ao voltar o broker |
| Fila inexistente (consumidor nunca subiu) | `ultimoErro` "mensagem devolvida pelo broker" | automática quando o consumidor declarar a fila |
| Consumidor parado | console RabbitMQ (`:15672`): mensagens prontas em `registro.aprovacoes` | automática ao reiniciar o consumidor |
| Banco do registro fora / erro ao gravar | log ERROR do consumidor; mensagens na DLQ após as tentativas | corrigir e `POST /api/operacao/publicacoes/{id}/reenvio` (ou mover da DLQ pelo console — "Move messages") |
| Mensagem fora do contrato | log ERROR com o motivo (uma linha por tentativa); na DLQ após ~15 s | corrigir o produtor; mensagem fica na DLQ para análise |
| Reenvio/reentrega | log INFO "Mensagem REPETIDA ignorada" | nenhuma (idempotente) |

## 8. Demonstração (ver também `docs/parte2/roteiro-demonstracao-parte2.http`)

```bash
# consumidor parado
docker compose stop registro-aprovacoes
curl -u ana:ana123 -X POST http://localhost:8080/api/planos/15/aprovacao      # 200
#   console http://localhost:15672 → fila registro.aprovacoes com 1 mensagem
curl http://localhost:8080/api/registros/15                                    # 503 (serviço fora)
docker compose start registro-aprovacoes && sleep 15
curl http://localhost:8080/api/registros/15                                    # 200

# broker e produtor interrompidos
docker compose stop rabbitmq
curl -u ana:ana123 -X POST http://localhost:8080/api/planos/16/aprovacao      # 200 mesmo sem broker
curl -u ana:ana123 "http://localhost:8080/api/operacao/publicacoes?estado=PENDENTE"   # tentativas, ultimoErro
docker compose stop gestao-planos            # produtor interrompido com a mensagem pendente
docker compose start rabbitmq && docker compose start gestao-planos && sleep 30
curl http://localhost:8080/api/registros/16                                    # 200

# reenvio sem duplicar
curl -u ana:ana123 -X POST http://localhost:8080/api/operacao/publicacoes/13/reenvio
docker compose logs registro-aprovacoes | grep REPETIDA
curl -s http://localhost:8080/api/registros | jq length                         # inalterado
```

## 9. Testes

| Teste | O que cobre |
|---|---|
| `ServicoPublicacaoDeAprovacoesTest` | carga inicial idempotente, reenvio só de plano aprovado, características da aeronave no evento |
| `ServicoAprovacaoTest` | aprovação desfeita não deixa evento; validação não publica |
| `ApiIntegracaoTest` (gestão) | outbox com 9 linhas iniciais; validar/aprovação malsucedida/cadastro indisponível não gravam; aprovação grava; cancelamento preserva; reenvio reaproveita a linha |
| `RetransmissorIntegracaoTest` (gestão, PostgreSQL + RabbitMQ) | carga inicial pelo broker; mensagem persistente, `messageId = eventoId`; PUBLICADA após confirm; reenvio repete o mesmo `eventoId`; nova inicialização não duplica |
| `ServicoRegistroTest`, `TradutorDaMensagemTest` | idempotência (inclusive concorrente), contrato v1, rejeição de versão/campos inválidos |
| `RegistroIntegracaoTest` (registro, PostgreSQL + RabbitMQ) | 3 entregas da mesma mensagem → 1 registro; mensagem inválida → DLQ; consulta REST com cópia integral |
