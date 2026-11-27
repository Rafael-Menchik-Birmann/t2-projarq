-- Um servidor PostgreSQL, uma BASE e um USUÁRIO por aplicação de negócio.
-- Cada aplicação só conhece as credenciais da própria base (propriedade separada dos dados).
CREATE USER gestao WITH PASSWORD 'gestao';
CREATE DATABASE gestao OWNER gestao;
REVOKE ALL ON DATABASE gestao FROM PUBLIC;
