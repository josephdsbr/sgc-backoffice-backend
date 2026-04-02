CREATE TABLE attendance_validation_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    attendance_id UUID NOT NULL REFERENCES attendances(id) ON DELETE CASCADE,
    phase VARCHAR(20) NOT NULL,
    indicator VARCHAR(120) NOT NULL,
    outcome CHAR(1) NOT NULL,
    related_attendance_id UUID REFERENCES attendances(id) ON DELETE SET NULL,
    details TEXT,
    occurred_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    CONSTRAINT chk_ave_phase CHECK (phase IN ('CREATE', 'START')),
    CONSTRAINT chk_ave_outcome CHECK (outcome IN ('I', 'B'))
);

CREATE INDEX idx_ave_attendance_id ON attendance_validation_events (attendance_id);
