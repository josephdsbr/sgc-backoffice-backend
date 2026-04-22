-- Seed local: usuário admin como OPERATOR (V10 insere antes da coluna role; default vira PROVIDER).
UPDATE users SET role = 'OPERATOR' WHERE login = 'admin';
