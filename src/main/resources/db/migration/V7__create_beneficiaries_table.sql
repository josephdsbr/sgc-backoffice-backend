CREATE TABLE beneficiaries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    plan_id UUID NOT NULL REFERENCES plans(id),
    active BOOLEAN NOT NULL DEFAULT true,
    card_number VARCHAR(50) NOT NULL,
    card_validity_date DATE NOT NULL,
    address_id UUID NOT NULL REFERENCES address(id),
    home_phone VARCHAR(20),
    mobile_phone VARCHAR(20) NOT NULL,
    rg VARCHAR(20),
    cpf VARCHAR(11) NOT NULL,
    email VARCHAR(255),
    birth_date DATE NOT NULL,
    responsible_name VARCHAR(255),
    responsible_cpf VARCHAR(11),
    responsible_rg VARCHAR(20),
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp
);

CREATE UNIQUE INDEX idx_beneficiaries_cpf ON beneficiaries (cpf);
CREATE INDEX idx_beneficiaries_active ON beneficiaries (active);
CREATE INDEX idx_beneficiaries_card_number ON beneficiaries (card_number);
CREATE INDEX idx_beneficiaries_plan_id ON beneficiaries (plan_id);
