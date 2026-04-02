ALTER TABLE attendances
    ADD COLUMN has_companion BOOLEAN NOT NULL DEFAULT true;

COMMENT ON COLUMN attendances.has_companion IS 'Informado na solicitação: se o paciente possui acompanhante no atendimento.';
