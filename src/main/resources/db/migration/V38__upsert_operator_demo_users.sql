-- Usuários de demonstração alinhados à matriz Operadora Saúde/Hospital (login / CNPJ / perfil).
-- Senha em texto: Password (BCrypt gerado com BCryptPasswordEncoder strength 10).
-- Só insere ou atualiza linhas quando já existe company com o CNPJ indicado (evita falha em bases vazias).

INSERT INTO users (id, login, email, password_hash, company_id, role, name)
SELECT gen_random_uuid(),
       'admin.operadora',
       'admin.operadora@demo.sgc.neat',
       '$2a$10$JEmICVNpHwm.oO0XjBbSs.RHwb6Chd4E8B3ALz7SQvjQJUw.gSO2e',
       c.id,
       'OPERATOR',
       'Administrador'
FROM company c
WHERE c.cnpj = '12345678000195'
LIMIT 1
ON CONFLICT (login) DO UPDATE SET
    email = EXCLUDED.email,
    password_hash = EXCLUDED.password_hash,
    company_id = EXCLUDED.company_id,
    role = EXCLUDED.role,
    name = EXCLUDED.name,
    updated_at = current_timestamp;

INSERT INTO users (id, login, email, password_hash, company_id, role, name)
SELECT gen_random_uuid(),
       'clínica.operadora',
       'clinica.operadora@demo.sgc.neat',
       '$2a$10$JEmICVNpHwm.oO0XjBbSs.RHwb6Chd4E8B3ALz7SQvjQJUw.gSO2e',
       c.id,
       'PROVIDER',
       'Rede Credenciada Clínica Médica'
FROM company c
WHERE c.cnpj = '12345678000195'
LIMIT 1
ON CONFLICT (login) DO UPDATE SET
    email = EXCLUDED.email,
    password_hash = EXCLUDED.password_hash,
    company_id = EXCLUDED.company_id,
    role = EXCLUDED.role,
    name = EXCLUDED.name,
    updated_at = current_timestamp;

INSERT INTO users (id, login, email, password_hash, company_id, role, name)
SELECT gen_random_uuid(),
       'homecare.operadora',
       'homecare.operadora@demo.sgc.neat',
       '$2a$10$JEmICVNpHwm.oO0XjBbSs.RHwb6Chd4E8B3ALz7SQvjQJUw.gSO2e',
       c.id,
       'PROVIDER',
       'Rede Credenciada Home Care'
FROM company c
WHERE c.cnpj = '12345678000195'
LIMIT 1
ON CONFLICT (login) DO UPDATE SET
    email = EXCLUDED.email,
    password_hash = EXCLUDED.password_hash,
    company_id = EXCLUDED.company_id,
    role = EXCLUDED.role,
    name = EXCLUDED.name,
    updated_at = current_timestamp;

INSERT INTO users (id, login, email, password_hash, company_id, role, name)
SELECT gen_random_uuid(),
       'liminar.operadora',
       'liminar.operadora@demo.sgc.neat',
       '$2a$10$JEmICVNpHwm.oO0XjBbSs.RHwb6Chd4E8B3ALz7SQvjQJUw.gSO2e',
       c.id,
       'PROVIDER',
       'Rede Conveniada Liminar'
FROM company c
WHERE c.cnpj = '11222333000181'
LIMIT 1
ON CONFLICT (login) DO UPDATE SET
    email = EXCLUDED.email,
    password_hash = EXCLUDED.password_hash,
    company_id = EXCLUDED.company_id,
    role = EXCLUDED.role,
    name = EXCLUDED.name,
    updated_at = current_timestamp;

INSERT INTO users (id, login, email, password_hash, company_id, role, name)
SELECT gen_random_uuid(),
       'emergencia.administrador',
       'emergencia.administrador@demo.sgc.neat',
       '$2a$10$JEmICVNpHwm.oO0XjBbSs.RHwb6Chd4E8B3ALz7SQvjQJUw.gSO2e',
       c.id,
       'EMERGENCY_STAFF',
       'Serviço Emergência Móvel (administrador)'
FROM company c
WHERE c.cnpj = '12345678000195'
LIMIT 1
ON CONFLICT (login) DO UPDATE SET
    email = EXCLUDED.email,
    password_hash = EXCLUDED.password_hash,
    company_id = EXCLUDED.company_id,
    role = EXCLUDED.role,
    name = EXCLUDED.name,
    updated_at = current_timestamp;

INSERT INTO users (id, login, email, password_hash, company_id, role, name)
SELECT gen_random_uuid(),
       'emergencia.tenico',
       'emergencia.tenico@demo.sgc.neat',
       '$2a$10$JEmICVNpHwm.oO0XjBbSs.RHwb6Chd4E8B3ALz7SQvjQJUw.gSO2e',
       c.id,
       'EMERGENCY_STAFF',
       'Serviço Emergência Móvel (técnico)'
FROM company c
WHERE c.cnpj = '12345678000195'
LIMIT 1
ON CONFLICT (login) DO UPDATE SET
    email = EXCLUDED.email,
    password_hash = EXCLUDED.password_hash,
    company_id = EXCLUDED.company_id,
    role = EXCLUDED.role,
    name = EXCLUDED.name,
    updated_at = current_timestamp;
