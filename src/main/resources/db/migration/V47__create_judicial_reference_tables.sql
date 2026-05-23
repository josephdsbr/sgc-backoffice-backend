CREATE TABLE districts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    state_code VARCHAR(2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    CONSTRAINT uk_districts_name_state UNIQUE (name, state_code)
);

CREATE INDEX idx_districts_active ON districts (active);

CREATE TABLE courts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    district_id UUID NOT NULL REFERENCES districts(id),
    name VARCHAR(255) NOT NULL,
    court_number VARCHAR(50),
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    CONSTRAINT uk_courts_district_name UNIQUE (district_id, name)
);

CREATE INDEX idx_courts_district_id ON courts (district_id);
CREATE INDEX idx_courts_active ON courts (active);

CREATE TABLE judges (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    court_id UUID NOT NULL REFERENCES courts(id),
    name VARCHAR(255) NOT NULL,
    registry_number VARCHAR(50),
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp
);

CREATE INDEX idx_judges_court_id ON judges (court_id);
CREATE INDEX idx_judges_active ON judges (active);
