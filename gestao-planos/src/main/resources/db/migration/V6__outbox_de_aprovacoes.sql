-- =====================================================================================
-- Etapa 4 — OUTBOX TRANSACIONAL das aprovações.
-- A linha é gravada na mesma transação que aprova o plano (reservas + situação APROVADO).
-- evento_id é determinístico por plano (UUID v3 de "plano-aprovado:<id>"), então registrar a
-- mesma aprovação de novo (reinicialização, carga inicial) não cria outra linha.
-- =====================================================================================
CREATE TABLE outbox_aprovacao (
    id                   BIGSERIAL    PRIMARY KEY,
    evento_id            UUID         NOT NULL,
    plano_id             BIGINT       NOT NULL REFERENCES plano_de_voo (id),
    versao_contrato      INTEGER      NOT NULL,
    tipo                 VARCHAR(40)  NOT NULL,
    payload              TEXT         NOT NULL,
    estado               VARCHAR(12)  NOT NULL,
    tentativas           INTEGER      NOT NULL DEFAULT 0,
    reenvios             INTEGER      NOT NULL DEFAULT 0,
    ultimo_erro          VARCHAR(1000),
    registrada_em        TIMESTAMPTZ  NOT NULL,
    proxima_tentativa_em TIMESTAMPTZ  NOT NULL,
    publicada_em         TIMESTAMPTZ,
    CONSTRAINT uk_outbox_evento UNIQUE (evento_id),
    CONSTRAINT uk_outbox_plano UNIQUE (plano_id),
    CONSTRAINT ck_outbox_estado CHECK (estado IN ('PENDENTE', 'PUBLICADA')),
    CONSTRAINT ck_outbox_publicada CHECK ((estado = 'PUBLICADA') = (publicada_em IS NOT NULL))
);

CREATE INDEX ix_outbox_pendentes ON outbox_aprovacao (proxima_tentativa_em) WHERE estado = 'PENDENTE';

-- Os planos inicialmente aprovados NÃO são inseridos aqui por SQL: na inicialização, a gestão executa o caso
-- de uso PublicarAprovacoesExistentes, que gera o mesmo evento do fluxo normal (AprovacaoEfetivada) e o
-- registra no outbox de forma idempotente; dali ele segue pelo RabbitMQ até o registro.
