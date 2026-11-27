-- =====================================================================================
-- Registro histórico das aprovações (banco próprio do serviço registro-aprovacoes).
-- Sem carga inicial por SQL: os planos inicialmente aprovados chegam pelo RabbitMQ, como qualquer outra
-- aprovação. evento_id e plano_id únicos garantem a ausência de duplicatas mesmo com entregas concorrentes.
-- =====================================================================================
CREATE TABLE registro_aprovacao (
    id                 BIGSERIAL    PRIMARY KEY,
    evento_id          UUID         NOT NULL,
    plano_id           BIGINT       NOT NULL,
    versao_contrato    INTEGER      NOT NULL,
    aprovado_em        TIMESTAMPTZ  NOT NULL,
    recebido_em        TIMESTAMPTZ  NOT NULL,
    criador            VARCHAR(40)  NOT NULL,
    piloto             VARCHAR(120),
    aeronave           VARCHAR(20),
    origem             VARCHAR(10)  NOT NULL,
    destino            VARCHAR(10)  NOT NULL,
    partida_prevista   TIMESTAMP    NOT NULL,
    chegada_prevista   TIMESTAMP,
    quantidade_trechos INTEGER      NOT NULL CHECK (quantidade_trechos > 0),
    conteudo           TEXT         NOT NULL,
    CONSTRAINT uk_registro_evento UNIQUE (evento_id),
    CONSTRAINT uk_registro_plano UNIQUE (plano_id)
);
