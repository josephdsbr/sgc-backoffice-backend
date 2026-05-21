-- Espelho local de V42 (profissionais da Rede Conveniada Liminar / CNPJ 11222333000181).

INSERT INTO professionals (id, name, company_id, cpf, phone, crm, email) VALUES
('a1000001-0000-4000-8000-000000000004', 'Dr. Paulo Nascimento', 'b0000001-0000-4000-8000-000000000003', '55566677788', '11955443322', 'CRM-SP 456789', 'paulo.nascimento@rede-liminar.demo'),
('a1000001-0000-4000-8000-000000000005', 'Dra. Juliana Moura', 'b0000001-0000-4000-8000-000000000003', '66677788899', '11944332211', 'CRM-SP 567890', 'juliana.moura@rede-liminar.demo'),
('a1000001-0000-4000-8000-000000000006', 'Dr. Ricardo Alves', 'b0000001-0000-4000-8000-000000000003', '77788899900', '11933221100', 'CRM-RJ 678901', 'ricardo.alves@rede-liminar.demo')
ON CONFLICT (id) DO NOTHING;
