-- =============================================================================
-- Seed de dados para ambiente LOCAL (executado apenas com profile 'local').
-- Ordem: address -> company -> users -> plans -> procedures -> plan_procedures -> beneficiaries
-- Versão V10 para rodar após V9 (rename tax_id -> cnpj).
-- =============================================================================

-- UUIDs fixos para referência entre tabelas
-- address
INSERT INTO address (id, postal_code, street, number, neighborhood, city, country) VALUES
('a0000001-0000-4000-8000-000000000001', '01310100', 'Av. Paulista', '1000', 'Bela Vista', 'São Paulo', 'Brasil'),
('a0000001-0000-4000-8000-000000000002', '20040020', 'Rua do Ouvidor', '50', 'Centro', 'Rio de Janeiro', 'Brasil'),
('a0000001-0000-4000-8000-000000000003', '30130100', 'Av. Afonso Pena', '1500', 'Centro', 'Belo Horizonte', 'Brasil');

-- company (O=Operadora, P=Prestadora); cnpj 14 dígitos sem formatação
INSERT INTO company (id, company_type, cnpj, legal_name, trade_name, email, website, primary_phone, secondary_phone, active, address_id) VALUES
('b0000001-0000-4000-8000-000000000001', 'O', '12345678000195', 'Operadora Saúde S.A.', 'Operadora Saúde', 'contato@operadorasaude.com.br', 'https://www.operadorasaude.com.br', '1133334444', '11987654321', true, 'a0000001-0000-4000-8000-000000000001'),
('b0000001-0000-4000-8000-000000000002', 'P', '98765432000111', 'Clínica Médica Ltda', 'Clínica Médica', 'contato@clinicamedica.com.br', 'https://www.clinicamedica.com.br', '2133335555', null, true, 'a0000001-0000-4000-8000-000000000002');

-- users (senha padrão local: 'password' - hash BCrypt)
INSERT INTO users (id, login, email, password_hash, company_id) VALUES
('c0000001-0000-4000-8000-000000000001', 'admin', 'admin@operadorasaude.com.br', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'b0000001-0000-4000-8000-000000000001'),
('c0000001-0000-4000-8000-000000000002', 'usuario.clinica', 'usuario@clinicamedica.com.br', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'b0000001-0000-4000-8000-000000000002');
-- Para outra senha, gere um hash com BCrypt (ex.: em Java: BCrypt.hashpw("suaSenha", BCrypt.gensalt())).

-- plans
INSERT INTO plans (id, name, active) VALUES
('d0000001-0000-4000-8000-000000000001', 'Plano Básico', true),
('d0000001-0000-4000-8000-000000000002', 'Plano Premium', true),
('d0000001-0000-4000-8000-000000000003', 'Plano Família', true);

-- procedures (códigos TISS/ANS exemplos)
INSERT INTO procedures (id, code, name, description) VALUES
('e0000001-0000-4000-8000-000000000001', '10101012', 'Consulta em consultório', 'Consulta médica em consultório ou no domicílio'),
('e0000001-0000-4000-8000-000000000002', '20101015', 'Consulta em pronto-socorro', 'Atendimento em pronto-socorro'),
('e0000001-0000-4000-8000-000000000003', '30701079', 'Hemograma completo', 'Hemograma com contagem de plaquetas'),
('e0000001-0000-4000-8000-000000000004', '40801020', 'Raio-X de tórax', 'Radiografia de tórax em uma incidência'),
('e0000001-0000-4000-8000-000000000005', '30901037', 'Glicemia em jejum', 'Dosagem de glicose em jejum');

-- plan_procedures (vincula planos aos procedimentos)
INSERT INTO plan_procedures (plan_id, procedure_id) VALUES
('d0000001-0000-4000-8000-000000000001', 'e0000001-0000-4000-8000-000000000001'),
('d0000001-0000-4000-8000-000000000001', 'e0000001-0000-4000-8000-000000000002'),
('d0000001-0000-4000-8000-000000000001', 'e0000001-0000-4000-8000-000000000003'),
('d0000001-0000-4000-8000-000000000002', 'e0000001-0000-4000-8000-000000000001'),
('d0000001-0000-4000-8000-000000000002', 'e0000001-0000-4000-8000-000000000002'),
('d0000001-0000-4000-8000-000000000002', 'e0000001-0000-4000-8000-000000000003'),
('d0000001-0000-4000-8000-000000000002', 'e0000001-0000-4000-8000-000000000004'),
('d0000001-0000-4000-8000-000000000002', 'e0000001-0000-4000-8000-000000000005'),
('d0000001-0000-4000-8000-000000000003', 'e0000001-0000-4000-8000-000000000001'),
('d0000001-0000-4000-8000-000000000003', 'e0000001-0000-4000-8000-000000000002'),
('d0000001-0000-4000-8000-000000000003', 'e0000001-0000-4000-8000-000000000003'),
('d0000001-0000-4000-8000-000000000003', 'e0000001-0000-4000-8000-000000000004'),
('d0000001-0000-4000-8000-000000000003', 'e0000001-0000-4000-8000-000000000005');

-- beneficiaries (endereço próprio; plano; cartão; dados pessoais)
INSERT INTO beneficiaries (id, plan_id, active, card_number, card_validity_date, address_id, home_phone, mobile_phone, rg, cpf, email, birth_date, responsible_name, responsible_cpf, responsible_rg) VALUES
('f0000001-0000-4000-8000-000000000001', 'd0000001-0000-4000-8000-000000000001', true, 'CART001', '2026-12-31', 'a0000001-0000-4000-8000-000000000003', '3133336666', '31999887766', 'MG1234567', '12345678901', 'joao.silva@email.com', '1985-03-15', null, null, null),
('f0000001-0000-4000-8000-000000000002', 'd0000001-0000-4000-8000-000000000002', true, 'CART002', '2026-06-30', 'a0000001-0000-4000-8000-000000000001', null, '11988776655', 'SP9876543', '98765432100', 'maria.santos@email.com', '1990-07-22', null, null, null),
('f0000001-0000-4000-8000-000000000003', 'd0000001-0000-4000-8000-000000000003', true, 'CART003', '2026-09-15', 'a0000001-0000-4000-8000-000000000002', '2133337777', '21977665544', 'RJ4567890', '11122233344', 'pedro.costa@email.com', '2015-01-10', 'Ana Costa', '55566677788', 'RJ1111111');
