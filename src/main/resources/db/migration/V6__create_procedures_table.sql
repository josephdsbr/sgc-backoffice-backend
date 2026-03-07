CREATE TABLE procedures (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp
);

CREATE TABLE plan_procedures (
    plan_id UUID NOT NULL REFERENCES plans(id),
    procedure_id UUID NOT NULL REFERENCES procedures(id),
    PRIMARY KEY (plan_id, procedure_id)
);

CREATE INDEX idx_plan_procedures_procedure_id ON plan_procedures (procedure_id);
