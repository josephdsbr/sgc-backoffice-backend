-- Seed local: preenche users.name para usuários já existentes.
-- Roda com profile 'local' (classpath:db/seed).

UPDATE users SET name = 'Admin Operadora Saúde' WHERE login = 'admin';
UPDATE users SET name = 'Usuário Clínica Médica' WHERE login = 'usuario.clinica';

UPDATE users
SET name = CASE role
               WHEN 'EMERGENCY_STAFF' THEN 'Equipe SAMU Base Central'
               ELSE login
            END
WHERE login IN ('emergencia.coordenador', 'emergencia.tecnico');

-- Fallback para qualquer registro que ainda esteja sem nome
UPDATE users SET name = login WHERE name IS NULL;

