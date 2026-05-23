INSERT INTO permissions (id, code, description, module) VALUES
('a4000001-0000-4000-8000-000000000029', 'action.admin.create_provider_company', 'Cadastrar empresa prestadora/associada', 'admin'),
('a4000001-0000-4000-8000-000000000030', 'action.admin.create_user', 'Cadastrar usuário', 'admin'),
('a4000001-0000-4000-8000-000000000031', 'action.admin.manage_user_permissions', 'Ajustar permissões/grupos de usuário', 'admin')
ON CONFLICT (code) DO UPDATE SET
    description = EXCLUDED.description,
    module = EXCLUDED.module,
    active = true,
    updated_at = current_timestamp;

INSERT INTO group_permissions (access_group_id, permission_id)
SELECT ag.id, p.id
FROM access_groups ag
JOIN permissions p ON p.code IN (
    'action.admin.create_provider_company',
    'action.admin.create_user',
    'action.admin.manage_user_permissions'
)
WHERE ag.name = 'Administrativo padrão'
  AND p.active = true
ON CONFLICT DO NOTHING;
