-- Renomeia tax_id para cnpj (domínio explícito para empresas no Brasil)
ALTER TABLE company RENAME COLUMN tax_id TO cnpj;

DROP INDEX IF EXISTS idx_company_tax_id;
CREATE UNIQUE INDEX idx_company_cnpj ON company (cnpj);
