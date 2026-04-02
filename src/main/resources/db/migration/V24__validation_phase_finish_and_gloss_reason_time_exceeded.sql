-- Fase FINISH em eventos de validação (ex.: TIME_OVERLAP na finalização)
ALTER TABLE attendance_validation_events DROP CONSTRAINT chk_ave_phase;
ALTER TABLE attendance_validation_events ADD CONSTRAINT chk_ave_phase
    CHECK (phase IN ('CREATE', 'START', 'FINISH'));

-- Motivo de glosa final para tempo de procedimento excedido (glosa automática)
INSERT INTO gloss_reasons (id, code, name, description, scope, active)
VALUES (
    'e0000001-0000-4000-8000-000000000099',
    'FINAL_PROCEDURE_TIME_EXCEEDED',
    'Tempo de procedimento excedido',
    'O tempo efetivo da consulta ultrapassou o previsto para o procedimento; ajuste manual pelo operador do plano.',
    'FINAL',
    true
);
