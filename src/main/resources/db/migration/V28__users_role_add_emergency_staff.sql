-- Perfil dedicado ao fluxo emergencial (ambulância / equipe de campo).
ALTER TABLE users DROP CONSTRAINT chk_users_role;
ALTER TABLE users ADD CONSTRAINT chk_users_role CHECK (role IN ('OPERATOR', 'PROVIDER', 'EMERGENCY_STAFF'));
