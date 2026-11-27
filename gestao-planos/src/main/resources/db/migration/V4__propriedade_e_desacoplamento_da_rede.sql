-- =====================================================================================
-- Parte 2 / Etapa 1 — preparação para a extração dos serviços.
--
-- 1) Usuários (HTTP Basic) e propriedade dos planos (criador).
-- 2) Instante da aprovação (dado do registro histórico).
-- 3) Desacoplamento do cadastro da rede: planos, trechos, pousos e reservas deixam de ter CHAVES
--    ESTRANGEIRAS para aeroporto/vaga/aerovia. Passam a guardar identificadores (código do aeroporto,
--    id da aerovia, aeroporto + número da vaga) e uma cópia dos dados usados no trecho. Os valores
--    são preenchidos a partir das tabelas atuais, então nenhum plano ou reserva existente é perdido.
--    As tabelas do cadastro continuam aqui, mas pertencem ao módulo "rede" até sua extração (etapa 3).
-- =====================================================================================

-- ------------------------------------------------------------------ 1) usuários e propriedade
CREATE TABLE usuario (
    login  VARCHAR(50)  PRIMARY KEY,
    nome   VARCHAR(255) NOT NULL,
    senha  VARCHAR(100) NOT NULL          -- {bcrypt}hash (DelegatingPasswordEncoder do Spring Security)
);

-- senhas iniciais: ana123, bruno123, carla123
INSERT INTO usuario (login, nome, senha) VALUES
    ('ana',   'Ana Souza',    '{bcrypt}$2a$10$uz4KrePURSQZKvw.E33wwetZ6.KBsRQqCe8Fn7i5rhZOGvcYUUj7K'),
    ('bruno', 'Bruno Lima',   '{bcrypt}$2a$10$TxRTN.sKi.PARYbfgjpPROy7Bjgu5j.m2nRK2CjnNBmjh.ft3ND/m'),
    ('carla', 'Carla Mendes', '{bcrypt}$2a$10$5qtZkUv85.Yr.1SJ8n84jeivNpoqnWqd.U5HhuaoEh0DS0to.Y8Y.');

ALTER TABLE plano_de_voo ADD COLUMN criador VARCHAR(50);
-- planos iniciais: ímpares de ana, pares de bruno (permite demonstrar a propriedade com dois usuários)
UPDATE plano_de_voo SET criador = CASE WHEN id % 2 = 1 THEN 'ana' ELSE 'bruno' END;
ALTER TABLE plano_de_voo ALTER COLUMN criador SET NOT NULL;
ALTER TABLE plano_de_voo ADD CONSTRAINT fk_plano_criador FOREIGN KEY (criador) REFERENCES usuario (login);
CREATE INDEX ix_plano_criador ON plano_de_voo (criador);

-- ------------------------------------------------------------------ 2) instante da aprovação
ALTER TABLE plano_de_voo ADD COLUMN aprovado_em TIMESTAMPTZ;
-- planos iniciais aprovados (e o cancelado, que foi aprovado antes): 30 dias antes da partida
UPDATE plano_de_voo
   SET aprovado_em = (partida_prevista - INTERVAL '30 days') AT TIME ZONE 'America/Sao_Paulo'
 WHERE situacao IN ('APROVADO', 'CANCELADO');
ALTER TABLE plano_de_voo ADD CONSTRAINT ck_plano_aprovado_em
    CHECK (situacao NOT IN ('APROVADO', 'CANCELADO') OR aprovado_em IS NOT NULL);

-- ------------------------------------------------------------------ 3) desacoplamento do cadastro da rede
-- origem e destino do plano: código do aeroporto do cadastro, sem FK
ALTER TABLE plano_de_voo DROP CONSTRAINT plano_de_voo_origem_codigo_fkey;
ALTER TABLE plano_de_voo DROP CONSTRAINT plano_de_voo_destino_codigo_fkey;

-- trecho: id da aerovia + cópia dos dados usados (aerovias são imutáveis no cadastro)
ALTER TABLE trecho ADD COLUMN aerovia_origem  VARCHAR(10);
ALTER TABLE trecho ADD COLUMN aerovia_destino VARCHAR(10);
ALTER TABLE trecho ADD COLUMN distancia_km    DOUBLE PRECISION;
UPDATE trecho t
   SET aerovia_origem = a.origem_codigo, aerovia_destino = a.destino_codigo, distancia_km = a.distancia_km
  FROM aerovia a
 WHERE a.id = t.aerovia_id;
ALTER TABLE trecho ALTER COLUMN aerovia_origem  SET NOT NULL;
ALTER TABLE trecho ALTER COLUMN aerovia_destino SET NOT NULL;
ALTER TABLE trecho ALTER COLUMN distancia_km    SET NOT NULL;
ALTER TABLE trecho ADD CONSTRAINT ck_trecho_distancia CHECK (distancia_km > 0);
ALTER TABLE trecho DROP CONSTRAINT trecho_aerovia_id_fkey;

-- pouso: vaga identificada por aeroporto + número (a existência da vaga é do cadastro)
ALTER TABLE passagem_aeroporto ADD COLUMN vaga_aeroporto VARCHAR(10);
ALTER TABLE passagem_aeroporto ADD COLUMN vaga_numero    INTEGER;
UPDATE passagem_aeroporto p
   SET vaga_aeroporto = v.aeroporto_codigo, vaga_numero = v.numero
  FROM vaga v
 WHERE v.id = p.vaga_id;
ALTER TABLE passagem_aeroporto DROP CONSTRAINT ck_pouso_tem_vaga;
ALTER TABLE passagem_aeroporto DROP COLUMN vaga_id;
ALTER TABLE passagem_aeroporto ADD CONSTRAINT ck_pouso_tem_vaga
    CHECK (tipo <> 'POUSO' OR (vaga_aeroporto IS NOT NULL AND vaga_numero IS NOT NULL AND permanencia_min IS NOT NULL));

-- reserva: a OCUPAÇÃO continua sendo da gestão; o recurso é identificado sem FK para o cadastro
ALTER TABLE reserva ADD COLUMN vaga_aeroporto VARCHAR(10);
ALTER TABLE reserva ADD COLUMN vaga_numero    INTEGER;
UPDATE reserva r
   SET vaga_aeroporto = v.aeroporto_codigo, vaga_numero = v.numero
  FROM vaga v
 WHERE v.id = r.vaga_id;
ALTER TABLE reserva DROP CONSTRAINT ck_reserva_recurso;
DROP INDEX uk_reserva_vaga_slot;
ALTER TABLE reserva DROP COLUMN vaga_id;
ALTER TABLE reserva DROP CONSTRAINT reserva_aerovia_id_fkey;
ALTER TABLE reserva ADD CONSTRAINT ck_reserva_recurso CHECK (
    (tipo = 'AEROVIA' AND aerovia_id IS NOT NULL AND altitude_pes IS NOT NULL
                      AND vaga_aeroporto IS NULL AND vaga_numero IS NULL)
 OR (tipo = 'VAGA'    AND vaga_aeroporto IS NOT NULL AND vaga_numero IS NOT NULL
                      AND aerovia_id IS NULL AND altitude_pes IS NULL));
-- exclusividade continua garantida pelo banco da gestão (mesma regra, novas colunas)
CREATE UNIQUE INDEX uk_reserva_vaga_slot ON reserva (vaga_aeroporto, vaga_numero, slot_inicio) WHERE tipo = 'VAGA';
