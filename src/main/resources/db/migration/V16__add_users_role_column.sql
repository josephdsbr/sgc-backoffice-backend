-- Papel do usuário no backoffice: operadora (analisa/glosa) ou prestadora (solicita/inicia atendimento)
ALTER TABLE users
    ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'PROVIDER';

ALTER TABLE users
    ADD CONSTRAINT chk_users_role CHECK (role IN ('OPERATOR', 'PROVIDER'));

CREATE INDEX idx_users_role ON users (role);
