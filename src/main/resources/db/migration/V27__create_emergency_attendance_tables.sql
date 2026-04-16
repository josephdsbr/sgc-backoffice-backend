CREATE TABLE emergency_attendances (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    occurrence_number VARCHAR(50) NOT NULL UNIQUE,
    status VARCHAR(30) NOT NULL,
    occurrence_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    occurrence_place VARCHAR(255),
    street VARCHAR(255),
    street_number VARCHAR(30),
    neighborhood VARCHAR(255),
    city VARCHAR(255),
    nearby_reference VARCHAR(255),
    patient_name VARCHAR(255),
    patient_age INTEGER,
    patient_cpf VARCHAR(11),
    patient_document VARCHAR(30),
    support_flags TEXT,
    team_nurse VARCHAR(255),
    team_nursing_technician VARCHAR(255),
    team_driver VARCHAR(255),
    communication_at TIMESTAMP(6),
    departure_at TIMESTAMP(6),
    arrival_at TIMESTAMP(6),
    departure_from_scene_at TIMESTAMP(6),
    destination_at TIMESTAMP(6),
    return_at TIMESTAMP(6),
    samu_base_at TIMESTAMP(6),
    qta_flags TEXT,
    nature_flags TEXT,
    antecedent_flags TEXT,
    presumed_severity VARCHAR(20),
    local_assessment_flags TEXT,
    confirmed_severity VARCHAR(20),
    consciousness_flags TEXT,
    motor_function_flags TEXT,
    skin_mucosa_flags TEXT,
    respiratory_flags TEXT,
    cardiovascular_flags TEXT,
    chief_complaint TEXT,
    destination_label VARCHAR(255),
    destination_other VARCHAR(255),
    notes TEXT,
    reviewed_at TIMESTAMP(6),
    reviewed_by UUID REFERENCES users(id),
    review_decision VARCHAR(30),
    review_notes TEXT,
    created_by UUID NOT NULL REFERENCES users(id),
    last_updated_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    CONSTRAINT chk_emergency_attendance_status CHECK (status IN ('OPEN', 'IN_PROGRESS', 'CLOSED', 'REVIEWED')),
    CONSTRAINT chk_emergency_presumed_severity CHECK (
        presumed_severity IS NULL OR presumed_severity IN ('ILESO', 'PEQUENA', 'MEDIA', 'SEVERA', 'MORTE', 'INDETERMINADA')
    ),
    CONSTRAINT chk_emergency_confirmed_severity CHECK (
        confirmed_severity IS NULL OR confirmed_severity IN ('ILESO', 'PEQUENA', 'MEDIA', 'SEVERA', 'MORTE', 'INDETERMINADA')
    ),
    CONSTRAINT chk_emergency_review_decision CHECK (
        review_decision IS NULL OR review_decision IN ('APPROVED', 'NEEDS_COMPLEMENT', 'REJECTED')
    )
);

CREATE INDEX idx_emergency_attendances_occurrence_at ON emergency_attendances (occurrence_at);
CREATE INDEX idx_emergency_attendances_status ON emergency_attendances (status);
CREATE INDEX idx_emergency_attendances_patient_cpf ON emergency_attendances (patient_cpf);

CREATE TABLE emergency_vital_signs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    attendance_id UUID NOT NULL REFERENCES emergency_attendances(id),
    measured_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    moment_label VARCHAR(20),
    blood_pressure VARCHAR(20),
    heart_rate INTEGER,
    respiratory_rate INTEGER,
    oxygen_saturation DOUBLE PRECISION,
    axillary_temperature DOUBLE PRECISION,
    glycemia INTEGER,
    apgar INTEGER,
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp
);

CREATE INDEX idx_emergency_vital_signs_attendance ON emergency_vital_signs (attendance_id, measured_at);

CREATE TABLE emergency_procedures (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    attendance_id UUID NOT NULL REFERENCES emergency_attendances(id),
    procedure_name VARCHAR(120) NOT NULL,
    notes TEXT,
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp
);

CREATE INDEX idx_emergency_procedures_attendance ON emergency_procedures (attendance_id, created_at);

CREATE TABLE emergency_audit_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    attendance_id UUID REFERENCES emergency_attendances(id),
    user_id UUID NOT NULL REFERENCES users(id),
    action VARCHAR(30) NOT NULL,
    summary TEXT,
    ip_address VARCHAR(45),
    user_agent VARCHAR(255),
    occurred_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    CONSTRAINT chk_emergency_audit_action CHECK (action IN ('CREATED', 'UPDATED', 'STARTED', 'CLOSED', 'REVIEWED', 'LOOKUP_CPF'))
);

CREATE INDEX idx_emergency_audit_attendance ON emergency_audit_events (attendance_id, occurred_at);
