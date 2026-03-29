CREATE TABLE attendances (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    status VARCHAR(50) NOT NULL,
    beneficiary_id UUID NOT NULL REFERENCES beneficiaries(id),
    professional_id UUID NOT NULL REFERENCES professionals(id),
    company_id UUID NOT NULL REFERENCES company(id),
    injunction_id UUID REFERENCES injunctions(id),
    location_description TEXT,
    observation TEXT,
    requested_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    requested_by UUID REFERENCES users(id),
    start_approved_at TIMESTAMP(6),
    start_approved_by UUID REFERENCES users(id),
    start_glossed_at TIMESTAMP(6),
    start_glossed_by UUID REFERENCES users(id),
    started_at TIMESTAMP(6),
    finished_at TIMESTAMP(6),
    operator_final_decision_at TIMESTAMP(6),
    operator_final_decision_by UUID REFERENCES users(id),
    operator_final_decision VARCHAR(20),
    operator_final_notes TEXT,
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    CONSTRAINT chk_attendances_status CHECK (status IN (
        'REQUESTED',
        'START_APPROVED',
        'START_GLOSSED',
        'IN_PROGRESS',
        'FINISHED_PENDING_REVIEW',
        'FINISHED_CONFIRMED',
        'FINISHED_GLOSSED',
        'CANCELLED'
    )),
    CONSTRAINT chk_attendances_operator_final CHECK (
        operator_final_decision IS NULL OR operator_final_decision IN ('CONFIRMED', 'GLOSSED')
    )
);

CREATE INDEX idx_attendances_status ON attendances (status);
CREATE INDEX idx_attendances_professional_status ON attendances (professional_id, status);
CREATE INDEX idx_attendances_company ON attendances (company_id);
CREATE INDEX idx_attendances_beneficiary ON attendances (beneficiary_id);
