CREATE TABLE prescriptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES company(id),
    beneficiary_id UUID NOT NULL REFERENCES beneficiaries(id),
    professional_id UUID NOT NULL REFERENCES professionals(id),
    attendance_id UUID REFERENCES attendances(id),
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    issued_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    notes TEXT,
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    CONSTRAINT chk_prescriptions_status CHECK (status IN ('DRAFT', 'ISSUED', 'CANCELLED'))
);

CREATE INDEX idx_prescriptions_company_id ON prescriptions (company_id);
CREATE INDEX idx_prescriptions_beneficiary_id ON prescriptions (beneficiary_id);
CREATE INDEX idx_prescriptions_attendance_id ON prescriptions (attendance_id);
CREATE INDEX idx_prescriptions_status ON prescriptions (status);
CREATE INDEX idx_prescriptions_issued_at ON prescriptions (issued_at);

CREATE TABLE prescription_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    prescription_id UUID NOT NULL REFERENCES prescriptions(id) ON DELETE CASCADE,
    medication_name VARCHAR(255) NOT NULL,
    dosage VARCHAR(100),
    frequency VARCHAR(100),
    duration_days INTEGER,
    instructions TEXT,
    sort_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp
);

CREATE INDEX idx_prescription_items_prescription_id ON prescription_items (prescription_id);
