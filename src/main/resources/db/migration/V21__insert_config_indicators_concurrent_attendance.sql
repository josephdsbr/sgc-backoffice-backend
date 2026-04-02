-- Conflitos de atendimento em andamento (política INFORM vs BLOCK via config_indicators.value_code: I ou B)
INSERT INTO config_indicators (id, indicator, value_code, active)
VALUES
    ('a3000001-0000-4000-8000-00000000000d', 'PROFESSIONAL_IN_PROGRESS_CONFLICT', 'B', true),
    ('a3000001-0000-4000-8000-00000000000e', 'BENEFICIARY_IN_PROGRESS_CONFLICT', 'B', true);
