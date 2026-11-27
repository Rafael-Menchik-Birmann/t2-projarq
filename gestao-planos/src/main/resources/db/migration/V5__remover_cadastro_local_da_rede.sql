-- =====================================================================================
-- Parte 2 / Etapa 3 — o cadastro da rede aérea foi extraído para o microsserviço "cadastro-rede",
-- com banco próprio e a mesma carga inicial (POA, FLN, CWB, GRU, vagas e R1–R8).
--
-- Desde a V4 nenhum dado da gestão referencia estas tabelas (planos, trechos, pousos e reservas guardam
-- identificadores e cópias dos dados usados). Elas são removidas para que a gestão NÃO mantenha um
-- segundo cadastro mestre. A partir daqui a gestão obtém a rede exclusivamente pela API HTTP do cadastro.
-- =====================================================================================
DROP TRIGGER tg_aerovia_imutavel ON aerovia;
DROP FUNCTION impedir_alteracao_aerovia();
DROP TABLE aerovia;
DROP TABLE vaga;
DROP TABLE aeroporto;
