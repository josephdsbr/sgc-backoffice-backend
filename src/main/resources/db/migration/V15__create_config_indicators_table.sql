CREATE TABLE config_indicators (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    indicator VARCHAR(120) NOT NULL,
    value_code CHAR(1) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp
);

CREATE UNIQUE INDEX idx_config_indicators_indicator ON config_indicators (indicator);
CREATE INDEX idx_config_indicators_active ON config_indicators (active);

ALTER TABLE config_indicators
    ADD CONSTRAINT chk_config_indicators_value_code
        CHECK (value_code IN ('S', 'N', 'I', 'B'));
