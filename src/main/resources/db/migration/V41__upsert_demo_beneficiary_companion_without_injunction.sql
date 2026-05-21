-- Beneficiária demo CART004 (acompanhante, sem liminar) — idempotente em qualquer ambiente com plano V10.
-- Espelha V40__seed_local_attendance_companion_without_injunction.sql para bases sem profile local.

INSERT INTO address (id, postal_code, street, number, neighborhood, city, country)
VALUES ('a0000001-0000-4000-8000-000000000005', '01311000', 'Rua Augusta', '500', 'Consolação', 'São Paulo', 'Brasil')
ON CONFLICT (id) DO NOTHING;

INSERT INTO beneficiaries (
    id, plan_id, active, card_number, card_validity_date, address_id,
    home_phone, mobile_phone, rg, cpf, email, birth_date,
    responsible_name, responsible_cpf, responsible_rg
)
SELECT
    'f0000001-0000-4000-8000-000000000004',
    'd0000001-0000-4000-8000-000000000002',
    true,
    'CART004',
    '2027-03-31',
    'a0000001-0000-4000-8000-000000000005',
    '1133338888',
    '11977665533',
    'SP4455667',
    '44455566677',
    'luciana.ferreira@email.com',
    '1978-11-20',
    NULL, NULL, NULL
WHERE EXISTS (SELECT 1 FROM plans WHERE id = 'd0000001-0000-4000-8000-000000000002')
  AND NOT EXISTS (SELECT 1 FROM beneficiaries WHERE card_number = 'CART004');

INSERT INTO attendances (
    id, status, attendance_type, beneficiary_id, professional_id, company_id,
    injunction_id, location_description, observation, has_companion, requested_at, requested_by
)
SELECT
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
WHERE EXISTS (SELECT 1 FROM beneficiaries WHERE id = 'f0000001-0000-4000-8000-000000000004')
  AND EXISTS (SELECT 1 FROM professionals WHERE id = 'a1000001-0000-4000-8000-000000000003')
  AND EXISTS (SELECT 1 FROM company WHERE id = 'b0000001-0000-4000-8000-000000000002')
  AND EXISTS (SELECT 1 FROM users WHERE id = 'c0000001-0000-4000-8000-000000000002')
  AND NOT EXISTS (SELECT 1 FROM attendances WHERE id = 'b3000001-0000-4000-8000-000000000001');
