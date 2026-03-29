CREATE TABLE professionals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    company_id UUID NOT NULL REFERENCES company(id),
    cpf VARCHAR(11),
    phone VARCHAR(20),
    crm VARCHAR(50),
    email VARCHAR(255),
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp
);

CREATE INDEX idx_professionals_company_id ON professionals (company_id);
CREATE UNIQUE INDEX idx_professionals_cpf ON professionals (cpf) WHERE cpf IS NOT NULL;
