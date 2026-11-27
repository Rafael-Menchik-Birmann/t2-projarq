-- =====================================================================================
-- Dados iniciais: planos de voo e reservas.
--
-- DATA DE REFERÊNCIA: placeholder ${data_referencia} (padrão 2027-01-15; ver application.yml).
--
-- As reservas abaixo são CONSEQUÊNCIA dos planos aprovados: correspondem exatamente aos slots
-- que o sistema calcula para cada trecho (duração = distância / velocidade, arredondada para
-- cima ao minuto) e para cada pouso (permanência). Isso é conferido pelo teste
-- DadosIniciaisIT, que recalcula as reservas a partir dos planos e compara com o banco.
--
-- Ocupação na data de referência: 7 das 8 aerovias (R1, R2, R3, R4, R6, R7, R8) possuem
-- reservas (87,5% ≥ 60%); R5 fica livre. Há recursos livres e ocupados em todos os horários.
-- =====================================================================================

INSERT INTO plano_de_voo (id, piloto_id, aeronave_prefixo, origem_codigo, destino_codigo, partida_prevista, situacao) VALUES
    ( 1, 1, 'PR-GOA', 'POA', 'GRU', DATE '${data_referencia}' + TIME '08:10', 'APROVADO'),   -- GOL POA→GRU direto
    ( 2, 2, 'PR-AZU', 'POA', 'CWB', DATE '${data_referencia}' + TIME '10:40', 'APROVADO'),   -- Azul POA→CWB sobrevoando FLN
    ( 3, 3, 'PR-LTM', 'GRU', 'POA', DATE '${data_referencia}' + TIME '02:00', 'APROVADO'),   -- Cargueiro na madrugada
    ( 4, 4, 'PP-JET', 'FLN', 'GRU', DATE '${data_referencia}' + TIME '14:15', 'APROVADO'),   -- Jato executivo com pouso intermediário em CWB
    ( 5, 5, 'PR-SID', 'GRU', 'CWB', DATE '${data_referencia}' + TIME '04:30', 'APROVADO'),   -- Cargueiro; permanência atravessa as 06:00
    ( 6, 6, 'PR-ATR', 'POA', 'FLN', DATE '${data_referencia}' + TIME '12:00', 'APROVADO'),   -- ATR POA→FLN
    ( 7, 6, 'PR-ATR', 'FLN', 'POA', DATE '${data_referencia}' + TIME '17:20', 'APROVADO'),   -- ATR volta FLN→POA
    ( 8, 1, 'PR-GOA', 'POA', 'GRU', TIMESTAMP '2026-09-10 08:10', 'APROVADO'),   -- Voo já EXECUTADO (partida no passado): não pode ser cancelado
    ( 9, 2, 'PR-AZU', 'POA', 'FLN', DATE '${data_referencia}' + TIME '16:00', 'CANCELADO'),   -- Cancelado: reservas já liberadas
    (10, 3, 'PR-GOA', 'POA', 'CWB', DATE '${data_referencia}' + TIME '09:00', 'ABANDONADO'),   -- Abandonado com percurso incompleto
    (11, 1, 'PR-GOA', 'CWB', 'FLN', DATE '${data_referencia}' + TIME '19:10', 'EM_EDICAO'),   -- Em edição, válido
    (12, 2, 'PR-AZU', 'CWB', 'FLN', DATE '${data_referencia}' + TIME '19:40', 'EM_EDICAO');   -- Em edição, válido; conflita com o 11 (R5/31000, slot 19h) se o 11 for aprovado antes

INSERT INTO passagem_aeroporto (id, tipo, permanencia_min, vaga_id) VALUES
    ( 1, 'POUSO', 60, (SELECT id FROM vaga WHERE aeroporto_codigo = 'GRU' AND numero = 10)),
    ( 2, 'SOBREVOO', NULL, NULL),
    ( 3, 'POUSO', 45, (SELECT id FROM vaga WHERE aeroporto_codigo = 'CWB' AND numero = 5)),
    ( 4, 'POUSO', 120, (SELECT id FROM vaga WHERE aeroporto_codigo = 'POA' AND numero = 1)),
    ( 5, 'POUSO', 30, (SELECT id FROM vaga WHERE aeroporto_codigo = 'CWB' AND numero = 3)),
    ( 6, 'POUSO', 60, (SELECT id FROM vaga WHERE aeroporto_codigo = 'GRU' AND numero = 20)),
    ( 7, 'POUSO', 90, (SELECT id FROM vaga WHERE aeroporto_codigo = 'CWB' AND numero = 1)),
    ( 8, 'POUSO', 120, (SELECT id FROM vaga WHERE aeroporto_codigo = 'FLN' AND numero = 1)),
    ( 9, 'POUSO', 40, (SELECT id FROM vaga WHERE aeroporto_codigo = 'POA' AND numero = 2)),
    (10, 'POUSO', 60, (SELECT id FROM vaga WHERE aeroporto_codigo = 'GRU' AND numero = 10)),
    (11, 'POUSO', 30, (SELECT id FROM vaga WHERE aeroporto_codigo = 'FLN' AND numero = 2)),
    (12, 'SOBREVOO', NULL, NULL),
    (13, 'POUSO', 60, (SELECT id FROM vaga WHERE aeroporto_codigo = 'FLN' AND numero = 5)),
    (14, 'POUSO', 30, (SELECT id FROM vaga WHERE aeroporto_codigo = 'FLN' AND numero = 6));

-- chegada_prevista = entrada_prevista + duração calculada (indicada no comentário)
INSERT INTO trecho (id, plano_id, ordem, aerovia_id, altitude_pes, entrada_prevista, chegada_prevista, passagem_id) VALUES
    ( 1,  1, 1, 'R2', 30000, DATE '${data_referencia}' + TIME '08:10', DATE '${data_referencia}' + TIME '09:12',  1),   -- 62 min
    ( 2,  2, 1, 'R1', 32000, DATE '${data_referencia}' + TIME '10:40', DATE '${data_referencia}' + TIME '11:07',  2),   -- 27 min
    ( 3,  2, 2, 'R4', 32000, DATE '${data_referencia}' + TIME '11:07', DATE '${data_referencia}' + TIME '11:25',  3),   -- 18 min
    ( 4,  3, 1, 'R3', 33000, DATE '${data_referencia}' + TIME '02:00', DATE '${data_referencia}' + TIME '03:02',  4),   -- 62 min
    ( 5,  4, 1, 'R4', 26000, DATE '${data_referencia}' + TIME '14:15', DATE '${data_referencia}' + TIME '14:34',  5),   -- 19 min
    ( 6,  4, 2, 'R6', 26000, DATE '${data_referencia}' + TIME '15:04', DATE '${data_referencia}' + TIME '15:32',  6),   -- 28 min
    ( 7,  5, 1, 'R7', 29000, DATE '${data_referencia}' + TIME '04:30', DATE '${data_referencia}' + TIME '04:58',  7),   -- 28 min
    ( 8,  6, 1, 'R1', 29000, DATE '${data_referencia}' + TIME '12:00', DATE '${data_referencia}' + TIME '12:43',  8),   -- 43 min
    ( 9,  7, 1, 'R8', 28000, DATE '${data_referencia}' + TIME '17:20', DATE '${data_referencia}' + TIME '18:03',  9),   -- 43 min
    (10,  8, 1, 'R2', 30000, DATE '2026-09-10' + TIME '08:10', DATE '2026-09-10' + TIME '09:12', 10),   -- 62 min
    (11,  9, 1, 'R1', 30000, DATE '${data_referencia}' + TIME '16:00', DATE '${data_referencia}' + TIME '16:27', 11),   -- 27 min
    (12, 10, 1, 'R1', 30000, DATE '${data_referencia}' + TIME '09:00', DATE '${data_referencia}' + TIME '09:26', 12),   -- 26 min
    (13, 11, 1, 'R5', 31000, DATE '${data_referencia}' + TIME '19:10', DATE '${data_referencia}' + TIME '19:28', 13),   -- 18 min
    (14, 12, 1, 'R5', 31000, DATE '${data_referencia}' + TIME '19:40', DATE '${data_referencia}' + TIME '19:58', 14);   -- 18 min

-- Reservas dos planos APROVADOS (uma linha por recurso e por slot de 1 h)
INSERT INTO reserva (tipo, plano_id, slot_inicio, aerovia_id, altitude_pes, vaga_id) VALUES
    ('AEROVIA',  1, DATE '${data_referencia}' + TIME '08:00', 'R2', 30000, NULL),
    ('AEROVIA',  1, DATE '${data_referencia}' + TIME '09:00', 'R2', 30000, NULL),
    ('VAGA',     1, DATE '${data_referencia}' + TIME '09:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'GRU' AND numero = 10)),
    ('VAGA',     1, DATE '${data_referencia}' + TIME '10:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'GRU' AND numero = 10)),
    ('AEROVIA',  2, DATE '${data_referencia}' + TIME '10:00', 'R1', 32000, NULL),
    ('AEROVIA',  2, DATE '${data_referencia}' + TIME '11:00', 'R1', 32000, NULL),
    ('AEROVIA',  2, DATE '${data_referencia}' + TIME '11:00', 'R4', 32000, NULL),
    ('VAGA',     2, DATE '${data_referencia}' + TIME '11:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'CWB' AND numero = 5)),
    ('VAGA',     2, DATE '${data_referencia}' + TIME '12:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'CWB' AND numero = 5)),
    ('AEROVIA',  3, DATE '${data_referencia}' + TIME '02:00', 'R3', 33000, NULL),
    ('AEROVIA',  3, DATE '${data_referencia}' + TIME '03:00', 'R3', 33000, NULL),
    ('VAGA',     3, DATE '${data_referencia}' + TIME '03:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'POA' AND numero = 1)),
    ('VAGA',     3, DATE '${data_referencia}' + TIME '04:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'POA' AND numero = 1)),
    ('VAGA',     3, DATE '${data_referencia}' + TIME '05:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'POA' AND numero = 1)),
    ('AEROVIA',  4, DATE '${data_referencia}' + TIME '14:00', 'R4', 26000, NULL),
    ('VAGA',     4, DATE '${data_referencia}' + TIME '14:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'CWB' AND numero = 3)),
    ('VAGA',     4, DATE '${data_referencia}' + TIME '15:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'CWB' AND numero = 3)),
    ('AEROVIA',  4, DATE '${data_referencia}' + TIME '15:00', 'R6', 26000, NULL),
    ('VAGA',     4, DATE '${data_referencia}' + TIME '15:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'GRU' AND numero = 20)),
    ('VAGA',     4, DATE '${data_referencia}' + TIME '16:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'GRU' AND numero = 20)),
    ('AEROVIA',  5, DATE '${data_referencia}' + TIME '04:00', 'R7', 29000, NULL),
    ('VAGA',     5, DATE '${data_referencia}' + TIME '04:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'CWB' AND numero = 1)),
    ('VAGA',     5, DATE '${data_referencia}' + TIME '05:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'CWB' AND numero = 1)),
    ('VAGA',     5, DATE '${data_referencia}' + TIME '06:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'CWB' AND numero = 1)),
    ('AEROVIA',  6, DATE '${data_referencia}' + TIME '12:00', 'R1', 29000, NULL),
    ('VAGA',     6, DATE '${data_referencia}' + TIME '12:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'FLN' AND numero = 1)),
    ('VAGA',     6, DATE '${data_referencia}' + TIME '13:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'FLN' AND numero = 1)),
    ('VAGA',     6, DATE '${data_referencia}' + TIME '14:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'FLN' AND numero = 1)),
    ('AEROVIA',  7, DATE '${data_referencia}' + TIME '17:00', 'R8', 28000, NULL),
    ('AEROVIA',  7, DATE '${data_referencia}' + TIME '18:00', 'R8', 28000, NULL),
    ('VAGA',     7, DATE '${data_referencia}' + TIME '18:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'POA' AND numero = 2)),
    ('AEROVIA',  8, DATE '2026-09-10' + TIME '08:00', 'R2', 30000, NULL),
    ('AEROVIA',  8, DATE '2026-09-10' + TIME '09:00', 'R2', 30000, NULL),
    ('VAGA',     8, DATE '2026-09-10' + TIME '09:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'GRU' AND numero = 10)),
    ('VAGA',     8, DATE '2026-09-10' + TIME '10:00', NULL, NULL, (SELECT id FROM vaga WHERE aeroporto_codigo = 'GRU' AND numero = 10));

SELECT setval(pg_get_serial_sequence('plano_de_voo', 'id'), (SELECT MAX(id) FROM plano_de_voo));
SELECT setval(pg_get_serial_sequence('passagem_aeroporto', 'id'), (SELECT MAX(id) FROM passagem_aeroporto));
SELECT setval(pg_get_serial_sequence('trecho', 'id'), (SELECT MAX(id) FROM trecho));
