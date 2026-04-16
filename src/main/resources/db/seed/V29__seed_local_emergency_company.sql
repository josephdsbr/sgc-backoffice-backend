-- Empresa e usuários com perfil EMERGENCY_STAFF (ambiente local, profile 'local').
-- Senha padrão: 'password' (mesmo BCrypt dos demais seeds em V10).

INSERT INTO address (id, postal_code, street, number, neighborhood, city, country) VALUES
('a0000001-0000-4000-8000-000000000004', '04038001', 'Av. Paulista', '2000', 'Paraíso', 'São Paulo', 'Brasil');

INSERT INTO company (id, company_type, cnpj, legal_name, trade_name, email, website, primary_phone, secondary_phone, active, address_id) VALUES
('b0000001-0000-4000-8000-000000000003', 'P', '11222333000181', 'SAMU Base Central Ltda', 'SAMU Base Central', 'contato@samubasecentral.local', null, '1133445566', null, true, 'a0000001-0000-4000-8000-000000000004');

INSERT INTO users (id, login, email, password_hash, company_id, role) VALUES
('c0000001-0000-4000-8000-000000000004', 'emergencia.coordenador', 'coordenador@samubasecentral.local', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'b0000001-0000-4000-8000-000000000003', 'EMERGENCY_STAFF'),
('c0000001-0000-4000-8000-000000000005', 'emergencia.tecnico', 'tecnico@samubasecentral.local', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'b0000001-0000-4000-8000-000000000003', 'EMERGENCY_STAFF');
