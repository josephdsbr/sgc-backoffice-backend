ALTER TABLE attendances
    ADD COLUMN attendance_type VARCHAR(20) NOT NULL DEFAULT 'OPERATOR';

ALTER TABLE attendances
    ADD CONSTRAINT chk_attendances_attendance_type CHECK (attendance_type IN ('OPERATOR', 'HOMECARE', 'INJUNCTION'));

CREATE INDEX idx_attendances_attendance_type ON attendances (attendance_type);
