-- Hibernate valida outcome como VARCHAR; CHAR(1) no PostgreSQL vira bpchar e falha no ddl-auto=validate
ALTER TABLE attendance_validation_events
    ALTER COLUMN outcome TYPE VARCHAR(1);
