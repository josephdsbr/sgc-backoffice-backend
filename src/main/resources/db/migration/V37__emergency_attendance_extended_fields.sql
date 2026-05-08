-- Solicitante / medico / regulador
ALTER TABLE emergency_attendances
    ADD COLUMN requester_name VARCHAR(255),
    ADD COLUMN requester_phone VARCHAR(30),
    ADD COLUMN requester_relationship VARCHAR(120),
    ADD COLUMN doctor_name VARCHAR(255),
    ADD COLUMN doctor_crm VARCHAR(50),
    ADD COLUMN regulator_name VARCHAR(255),
    ADD COLUMN regulator_contact VARCHAR(120);

-- Exame e queixa ampliada
ALTER TABLE emergency_attendances
    ADD COLUMN digestive_flags TEXT,
    ADD COLUMN urinary_flags TEXT,
    ADD COLUMN chief_complaint_flags TEXT,
    ADD COLUMN chief_complaint_description TEXT;

-- Diagnostico e evolucao
ALTER TABLE emergency_attendances
    ADD COLUMN diagnosis_flags TEXT,
    ADD COLUMN diagnosis_other VARCHAR(500),
    ADD COLUMN interventions TEXT,
    ADD COLUMN nursing_evolution TEXT;

-- Objetos da vitima
ALTER TABLE emergency_attendances
    ADD COLUMN has_patient_belongings BOOLEAN,
    ADD COLUMN patient_belongings_description VARCHAR(500);

-- Procedimentos em checklist (flags CSV)
ALTER TABLE emergency_attendances
    ADD COLUMN procedure_respiratory_flags TEXT,
    ADD COLUMN procedure_venous_flags TEXT,
    ADD COLUMN procedure_general_flags TEXT,
    ADD COLUMN procedure_advanced_flags TEXT,
    ADD COLUMN procedure_ventilation_flags TEXT,
    ADD COLUMN procedure_other_text VARCHAR(500);

CREATE TABLE emergency_therapeutic_guidelines (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    attendance_id UUID NOT NULL REFERENCES emergency_attendances(id) ON DELETE CASCADE,
    fluid_type VARCHAR(255),
    volume VARCHAR(120),
    dose VARCHAR(120),
    medication VARCHAR(255),
    route VARCHAR(60),
    schedule VARCHAR(60),
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp
);

CREATE INDEX idx_emergency_therapeutic_guidelines_attendance
    ON emergency_therapeutic_guidelines (attendance_id, created_at);
