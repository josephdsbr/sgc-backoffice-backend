-- Médicos da Rede Conveniada Liminar (company CNPJ 11222333000181 — usuário liminar.operadora em V38).
-- Idempotente: insere apenas se a empresa existir e o profissional ainda não estiver cadastrado.

INSERT INTO professionals (id, name, company_id, cpf, phone, crm, email)
SELECT 'a1000001-0000-4000-8000-000000000004', 'Dr. Paulo Nascimento', c.id, '55566677788', '11955443322', 'CRM-SP 456789', 'paulo.nascimento@rede-liminar.demo'
FROM company c
WHERE c.cnpj = '11222333000181'
  AND NOT EXISTS (SELECT 1 FROM professionals WHERE id = 'a1000001-0000-4000-8000-000000000004');

INSERT INTO professionals (id, name, company_id, cpf, phone, crm, email)
SELECT 'a1000001-0000-4000-8000-000000000005', 'Dra. Juliana Moura', c.id, '66677788899', '11944332211', 'CRM-SP 567890', 'juliana.moura@rede-liminar.demo'
FROM company c
WHERE c.cnpj = '11222333000181'
  AND NOT EXISTS (SELECT 1 FROM professionals WHERE id = 'a1000001-0000-4000-8000-000000000005');

INSERT INTO professionals (id, name, company_id, cpf, phone, crm, email)
SELECT 'a1000001-0000-4000-8000-000000000006', 'Dr. Ricardo Alves', c.id, '77788899900', '11933221100', 'CRM-RJ 678901', 'ricardo.alves@rede-liminar.demo'
FROM company c
WHERE c.cnpj = '11222333000181'
  AND NOT EXISTS (SELECT 1 FROM professionals WHERE id = 'a1000001-0000-4000-8000-000000000006');
