-- =============================================================================
-- Seed local: beneficiário sem liminar + atendimento com acompanhante (has_companion).
-- Depende de V10 (plans, companies), V14 (professionals), V39 (attendance_type).
-- Caso de uso: testar biometria de COMPANION no início sem fluxo INJUNCTION.
-- =============================================================================

INSERT INTO address (id, postal_code, street, number, neighborhood, city, country) VALUES
('a0000001-0000-4000-8000-000000000005', '01311000', 'Rua Augusta', '500', 'Consolação', 'São Paulo', 'Brasil');

-- Beneficiária sem registro em injunctions (diferente de f001/f002/f003 do V14)
INSERT INTO beneficiaries (id, plan_id, active, card_number, card_validity_date, address_id, home_phone, mobile_phone, rg, cpf, email, birth_date, responsible_name, responsible_cpf, responsible_rg) VALUES
('f0000001-0000-4000-8000-000000000004', 'd0000001-0000-4000-8000-000000000002', true, 'CART004', '2027-03-31', 'a0000001-0000-4000-8000-000000000005', '1133338888', '11977665533', 'SP4455667', '44455566677', 'luciana.ferreira@email.com', '1978-11-20', null, null, null);

-- Atendimento solicitado: com acompanhante, sem liminar, tipo OPERATOR (rede convencional)
INSERT INTO attendances (
    id,
    status,
    attendance_type,
    beneficiary_id,
    professional_id,
    company_id,
    injunction_id,
    location_description,
    observation,
    has_companion,
    requested_at,
    requested_by
) VALUES (
    'b3000001-0000-4000-8000-000000000001',
    'REQUESTED',
    'OPERATOR',
    'f0000001-0000-4000-8000-000000000004',
    'a1000001-0000-4000-8000-000000000003',
    'b0000001-0000-4000-8000-000000000002',
    NULL,
    'Consultório 2 — Clínica Médica',
    'Demonstração: paciente com acompanhante presente; sem liminar vinculada ao atendimento.',
    true,
    current_timestamp,
    'c0000001-0000-4000-8000-000000000002'
);
