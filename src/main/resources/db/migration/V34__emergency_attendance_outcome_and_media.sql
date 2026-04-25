ALTER TABLE emergency_attendances
    ADD COLUMN released_on_scene BOOLEAN NOT NULL DEFAULT false,
    ADD COLUMN refused_removal BOOLEAN NOT NULL DEFAULT false,
    ADD COLUMN refused_care BOOLEAN NOT NULL DEFAULT false;

CREATE TABLE emergency_attendance_media (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    attendance_id UUID NOT NULL REFERENCES emergency_attendances(id) ON DELETE CASCADE,
    moment_code VARCHAR(50) NOT NULL,
    captured_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    ip_address VARCHAR(45),
    content_type VARCHAR(100) NOT NULL,
    file_name VARCHAR(255),
    file_size_bytes BIGINT,
    data BYTEA NOT NULL
);

CREATE INDEX idx_emergency_attendance_media_attendance
    ON emergency_attendance_media (attendance_id, captured_at);

CREATE INDEX idx_emergency_attendance_media_moment
    ON emergency_attendance_media (attendance_id, moment_code);

ALTER TABLE emergency_audit_events
    DROP CONSTRAINT chk_emergency_audit_action;

ALTER TABLE emergency_audit_events
    ADD CONSTRAINT chk_emergency_audit_action
    CHECK (action IN ('CREATED', 'UPDATED', 'STARTED', 'CLOSED', 'REVIEWED', 'LOOKUP_CPF', 'MEDIA_ADDED'));
