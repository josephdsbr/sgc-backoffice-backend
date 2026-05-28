-- Corrige typo do login de emergencia e redefine senha para todos os usuarios.
-- Senha em texto: password.
-- Hash BCrypt gerado com BCryptPasswordEncoder (strength 10), alinhado com a estrategia da aplicacao.

UPDATE users
SET login = 'emergencia.tecnico',
    email = 'emergencia.tecnico@demo.sgc.neat',
    updated_at = current_timestamp
WHERE login = 'emergencia.tenico'
  AND NOT EXISTS (
      SELECT 1
      FROM users existing_user
      WHERE existing_user.login = 'emergencia.tecnico'
  );

DELETE FROM users typo_user
WHERE typo_user.login = 'emergencia.tenico'
  AND EXISTS (
      SELECT 1
      FROM users existing_user
      WHERE existing_user.login = 'emergencia.tecnico'
  );

UPDATE users
SET email = 'emergencia.tecnico@demo.sgc.neat',
    updated_at = current_timestamp
WHERE login = 'emergencia.tecnico'
  AND email IS DISTINCT FROM 'emergencia.tecnico@demo.sgc.neat';

UPDATE users
SET password_hash = '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
    updated_at = current_timestamp
WHERE password_hash IS DISTINCT FROM '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG';
