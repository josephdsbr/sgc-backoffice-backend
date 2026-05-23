-- Comarcas, varas e juízes demo (profile local)
INSERT INTO districts (id, name, state_code, active) VALUES
('f0000001-0000-4000-8000-000000000001', 'Comarca de São Paulo', 'SP', true),
('f0000001-0000-4000-8000-000000000002', 'Comarca de Campinas', 'SP', true)
ON CONFLICT (name, state_code) DO UPDATE SET active = true, updated_at = current_timestamp;

INSERT INTO courts (id, district_id, name, court_number, active) VALUES
('f1000001-0000-4000-8000-000000000001', 'f0000001-0000-4000-8000-000000000001', '1ª Vara Cível', '1', true),
('f1000001-0000-4000-8000-000000000002', 'f0000001-0000-4000-8000-000000000001', '2ª Vara Cível', '2', true),
('f1000001-0000-4000-8000-000000000003', 'f0000001-0000-4000-8000-000000000002', 'Vara Única', '1', true)
ON CONFLICT (district_id, name) DO UPDATE SET active = true, updated_at = current_timestamp;

INSERT INTO judges (id, court_id, name, registry_number, active) VALUES
('f2000001-0000-4000-8000-000000000001', 'f1000001-0000-4000-8000-000000000001', 'Dr. João Silva', '12345-SP', true),
('f2000001-0000-4000-8000-000000000002', 'f1000001-0000-4000-8000-000000000002', 'Dra. Maria Santos', '67890-SP', true),
('f2000001-0000-4000-8000-000000000003', 'f1000001-0000-4000-8000-000000000003', 'Dr. Carlos Oliveira', '11111-SP', true)
ON CONFLICT (id) DO UPDATE SET
    court_id = EXCLUDED.court_id,
    name = EXCLUDED.name,
    registry_number = EXCLUDED.registry_number,
    active = EXCLUDED.active,
    updated_at = current_timestamp;
