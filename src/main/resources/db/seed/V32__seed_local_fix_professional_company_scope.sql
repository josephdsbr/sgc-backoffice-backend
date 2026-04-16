-- Ajuste local: profissional deve sempre pertencer a empresa Provider.
-- Corrige o vínculo do Dr. Carlos Mendes para a company prestadora.
UPDATE professionals
SET company_id = 'b0000001-0000-4000-8000-000000000002'
WHERE id = 'a1000001-0000-4000-8000-000000000001';

