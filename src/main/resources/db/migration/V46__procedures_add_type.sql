ALTER TABLE procedures ADD COLUMN type VARCHAR(20);

UPDATE procedures SET type = 'PROCEDURE' WHERE type IS NULL;

ALTER TABLE procedures ALTER COLUMN type SET NOT NULL;

ALTER TABLE procedures ADD CONSTRAINT chk_procedures_type CHECK (type IN ('EXAM', 'PROCEDURE'));

CREATE INDEX idx_procedures_type ON procedures (type);
