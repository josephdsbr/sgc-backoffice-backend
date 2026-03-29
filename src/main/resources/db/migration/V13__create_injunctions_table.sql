CREATE TABLE injunctions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    injunction_number VARCHAR(100) NOT NULL,
    beneficiary_id UUID NOT NULL REFERENCES beneficiaries(id),
    emission_date DATE,
    active BOOLEAN NOT NULL DEFAULT true,
    professional_id UUID NOT NULL REFERENCES professionals(id),
    injunction_text TEXT,
    procedure_id UUID NOT NULL REFERENCES procedures(id),
    session_quantity INTEGER,
    frequency_determined VARCHAR(100),
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp
);

CREATE INDEX idx_injunctions_beneficiary_id ON injunctions (beneficiary_id);
CREATE INDEX idx_injunctions_professional_id ON injunctions (professional_id);
CREATE INDEX idx_injunctions_procedure_id ON injunctions (procedure_id);
CREATE INDEX idx_injunctions_active ON injunctions (active);
CREATE UNIQUE INDEX idx_injunctions_number ON injunctions (injunction_number);
