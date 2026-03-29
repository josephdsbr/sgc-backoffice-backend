-- =============================================================================
-- Seed: profissionais e liminares (ambiente local).
-- Depende de V10 (company, beneficiaries, procedures).
-- =============================================================================

-- Atualiza procedures com tempo esperado e valor (opcional)
UPDATE procedures SET expected_application_minutes = 30, value = 150.00 WHERE id = 'e0000001-0000-4000-8000-000000000001';
UPDATE procedures SET expected_application_minutes = 45, value = 280.00 WHERE id = 'e0000001-0000-4000-8000-000000000002';
UPDATE procedures SET expected_application_minutes = 10, value = 25.00 WHERE id = 'e0000001-0000-4000-8000-000000000003';
UPDATE procedures SET expected_application_minutes = 15, value = 85.00 WHERE id = 'e0000001-0000-4000-8000-000000000004';
UPDATE procedures SET expected_application_minutes = 5, value = 12.00 WHERE id = 'e0000001-0000-4000-8000-000000000005';

-- professionals (UUIDs em hexadecimal: 0-9, a-f apenas)
INSERT INTO professionals (id, name, company_id, cpf, phone, crm, email) VALUES
('a1000001-0000-4000-8000-000000000001', 'Dr. Carlos Mendes', 'b0000001-0000-4000-8000-000000000001', '11122233344', '11999887766', 'CRM-SP 123456', 'carlos.mendes@operadorasaude.com.br'),
('a1000001-0000-4000-8000-000000000002', 'Dra. Ana Lima', 'b0000001-0000-4000-8000-000000000001', '22233344455', '11988776655', 'CRM-SP 234567', 'ana.lima@operadorasaude.com.br'),
('a1000001-0000-4000-8000-000000000003', 'Dr. Roberto Silva', 'b0000001-0000-4000-8000-000000000002', '33344455566', '2133334444', 'CRM-RJ 345678', 'roberto.silva@clinicamedica.com.br');

-- injunctions (liminares)
INSERT INTO injunctions (id, injunction_number, beneficiary_id, emission_date, active, professional_id, injunction_text, procedure_id, session_quantity, frequency_determined) VALUES
('a2000001-0000-4000-8000-000000000001', 'LIM-2026-001', 'f0000001-0000-4000-8000-000000000001', '2026-01-15', true, 'a1000001-0000-4000-8000-000000000001', 'Liminar concedida para cobertura de sessões de fisioterapia conforme laudo anexo.', 'e0000001-0000-4000-8000-000000000001', 12, '2x por semana'),
('a2000001-0000-4000-8000-000000000002', 'LIM-2026-002', 'f0000001-0000-4000-8000-000000000002', '2026-02-01', true, 'a1000001-0000-4000-8000-000000000002', null, 'e0000001-0000-4000-8000-000000000003', null, 'conforme necessidade'),
('a2000001-0000-4000-8000-000000000003', 'LIM-2026-003', 'f0000001-0000-4000-8000-000000000003', '2026-02-10', false, 'a1000001-0000-4000-8000-000000000003', 'Liminar para acompanhamento pediátrico.', 'e0000001-0000-4000-8000-000000000001', 24, '1x por semana');
