-- =====================================================================================
-- Dados iniciais: malha aérea inicial (enunciado), pilotos e aeronaves das três categorias.
-- =====================================================================================

-- ------------------------------------------------------------------ aeroportos e vagas
INSERT INTO aeroporto (codigo, nome) VALUES
    ('POA', 'Aeroporto Internacional Salgado Filho — Porto Alegre'),
    ('FLN', 'Aeroporto Internacional de Florianópolis/Hercílio Luz'),
    ('CWB', 'Aeroporto Internacional Afonso Pena — Curitiba'),
    ('GRU', 'Aeroporto Internacional de São Paulo/Guarulhos');

-- vagas numeradas de 1 a N em cada aeroporto
INSERT INTO vaga (aeroporto_codigo, numero) SELECT 'POA', n FROM generate_series(1, 41)  AS n;
INSERT INTO vaga (aeroporto_codigo, numero) SELECT 'FLN', n FROM generate_series(1, 16)  AS n;
INSERT INTO vaga (aeroporto_codigo, numero) SELECT 'CWB', n FROM generate_series(1, 26)  AS n;
INSERT INTO vaga (aeroporto_codigo, numero) SELECT 'GRU', n FROM generate_series(1, 115) AS n;

-- ------------------------------------------------------------------ aerovias (orientadas)
INSERT INTO aerovia (id, origem_codigo, destino_codigo, distancia_km) VALUES
    ('R1', 'POA', 'FLN', 363),
    ('R2', 'POA', 'GRU', 865),
    ('R3', 'GRU', 'POA', 865),
    ('R4', 'FLN', 'CWB', 245),
    ('R5', 'CWB', 'FLN', 245),
    ('R6', 'CWB', 'GRU', 360),
    ('R7', 'GRU', 'CWB', 360),
    ('R8', 'FLN', 'POA', 363);

-- ------------------------------------------------------------------ pilotos
INSERT INTO piloto (id, nome) VALUES
    (1, 'Ana Souza'),
    (2, 'Bruno Lima'),
    (3, 'Carla Mendes'),
    (4, 'Diego Rocha'),
    (5, 'Elisa Martins'),
    (6, 'Felipe Costa');
SELECT setval(pg_get_serial_sequence('piloto', 'id'), (SELECT MAX(id) FROM piloto));

-- ------------------------------------------------------------------ aeronaves
-- PARTICULAR: somente 25.000, 26.000 e 27.000 pés
INSERT INTO aeronave (prefixo, categoria, velocidade_cruzeiro_kmh, autonomia_km, empresa_manutencao) VALUES
    ('PP-JET', 'PARTICULAR', 780, 3600, 'TAM Aviação Executiva'),
    ('PT-LEV', 'PARTICULAR', 600,  900, 'Líder Aviação');   -- autonomia curta: útil para demonstrar autonomia insuficiente

-- PASSAGEIROS: altitudes >= 28.000 pés
INSERT INTO aeronave (prefixo, categoria, velocidade_cruzeiro_kmh, autonomia_km, companhia_aerea, capacidade_passageiros) VALUES
    ('PR-GOA', 'PASSAGEIROS', 840, 5400, 'GOL Linhas Aéreas', 186),
    ('PR-AZU', 'PASSAGEIROS', 830, 4800, 'Azul Linhas Aéreas', 136),
    ('PR-ATR', 'PASSAGEIROS', 510, 1500, 'Azul Conecta', 70);

-- CARGA: qualquer altitude, somente entre 00:00 (incl.) e 06:00 (excl.)
INSERT INTO aeronave (prefixo, categoria, velocidade_cruzeiro_kmh, autonomia_km, companhia_aerea, capacidade_carga_toneladas) VALUES
    ('PR-LTM', 'CARGA', 850, 6000, 'LATAM Cargo', 52.0),
    ('PR-SID', 'CARGA', 790, 3800, 'Sideral Linhas Aéreas', 20.0);
