CREATE TABLE gloss_reasons (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    scope VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    CONSTRAINT uq_gloss_reasons_code UNIQUE (code),
    CONSTRAINT chk_gloss_reasons_scope CHECK (scope IN ('START', 'FINAL', 'BOTH'))
);

CREATE INDEX idx_gloss_reasons_active ON gloss_reasons (active);
CREATE INDEX idx_gloss_reasons_scope ON gloss_reasons (scope);

INSERT INTO gloss_reasons (code, name, description, scope, active)
VALUES
    ('START_DOC_INCOMPLETE', 'Documentação incompleta', 'Falta documentação para liberar o início', 'START', true),
    ('START_OUTSIDE_NETWORK', 'Fora da rede credenciada', 'Prestador não credenciado para o procedimento', 'START', true),
    ('FINAL_VALUE_DIVERGENCE', 'Divergência de valores', 'Valores divergentes do contrato', 'FINAL', true),
    ('FINAL_SESSION_COUNT', 'Quantidade de sessões', 'Quantidade de sessões incompatível', 'FINAL', true);
