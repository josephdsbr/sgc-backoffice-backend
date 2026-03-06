CREATE TABLE company (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_type VARCHAR(1) NOT NULL,
    tax_id VARCHAR(14) NOT NULL,
    legal_name VARCHAR(255) NOT NULL,
    trade_name VARCHAR(255),
    email VARCHAR(255),
    website VARCHAR(500),
    primary_phone VARCHAR(20),
    secondary_phone VARCHAR(20),
    active BOOLEAN NOT NULL DEFAULT true,
    address_id UUID REFERENCES address(id),
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp
);

CREATE UNIQUE INDEX idx_company_tax_id ON company (tax_id);
CREATE INDEX idx_company_active ON company (active);
CREATE INDEX idx_company_company_type ON company (company_type);
