CREATE TABLE attendance_gloss_reasons (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    attendance_id UUID NOT NULL REFERENCES attendances(id) ON DELETE CASCADE,
    gloss_reason_id UUID NOT NULL REFERENCES gloss_reasons(id),
    stage VARCHAR(10) NOT NULL,
    notes TEXT,
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    CONSTRAINT chk_attendance_gloss_stage CHECK (stage IN ('START', 'FINAL'))
);

CREATE INDEX idx_attendance_gloss_attendance ON attendance_gloss_reasons (attendance_id);

CREATE TABLE attendance_geo_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    attendance_id UUID NOT NULL REFERENCES attendances(id) ON DELETE CASCADE,
    event_type VARCHAR(30) NOT NULL,
    captured_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    device_latitude DOUBLE PRECISION,
    device_longitude DOUBLE PRECISION,
    ip_address VARCHAR(45),
    ip_country VARCHAR(100),
    ip_region VARCHAR(100),
    ip_city VARCHAR(100),
    ip_latitude DOUBLE PRECISION,
    ip_longitude DOUBLE PRECISION,
    isp VARCHAR(255),
    ip_organization VARCHAR(255),
    vpn BOOLEAN,
    connection_type VARCHAR(50),
    raw_payload TEXT,
    CONSTRAINT chk_geo_event_type CHECK (event_type IN ('REQUEST', 'START', 'FINISH', 'PHOTO'))
);

CREATE INDEX idx_geo_events_attendance ON attendance_geo_events (attendance_id);

CREATE TABLE attendance_photos (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    attendance_id UUID NOT NULL REFERENCES attendances(id) ON DELETE CASCADE,
    subject VARCHAR(20) NOT NULL,
    moment VARCHAR(10) NOT NULL,
    captured_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    content_type VARCHAR(100) NOT NULL,
    file_name VARCHAR(255),
    file_size_bytes BIGINT,
    data BYTEA NOT NULL,
    CONSTRAINT chk_photo_subject CHECK (subject IN ('BENEFICIARY', 'COMPANION', 'PROFESSIONAL')),
    CONSTRAINT chk_photo_moment CHECK (moment IN ('START', 'END'))
);

CREATE INDEX idx_attendance_photos_attendance ON attendance_photos (attendance_id);
