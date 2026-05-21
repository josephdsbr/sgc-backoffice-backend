-- Grupos padrão RBAC e vínculo inicial de usuários por role (idempotente).

INSERT INTO access_groups (id, name, operator, active) VALUES
('g0000001-0000-4000-8000-000000000001', 'Administrativo padrão', true, true),
('g0000001-0000-4000-8000-000000000002', 'Atendimento padrão', false, true),
('g0000001-0000-4000-8000-000000000003', 'Emergência padrão', false, true)
ON CONFLICT (name) DO UPDATE SET
    operator = EXCLUDED.operator,
    active = true,
    updated_at = current_timestamp;

-- Administrativo padrão: cadastros + config + segurança + gerenciamento + monitoramento
INSERT INTO group_permissions (access_group_id, permission_id)
SELECT ag.id, p.id
FROM access_groups ag
JOIN permissions p ON p.code IN (
    'menu.cadastros.exames', 'menu.cadastros.procedimentos', 'menu.cadastros.beneficiarios',
    'menu.cadastros.prestadores', 'menu.cadastros.veiculos', 'menu.cadastros.liminares',
    'menu.cadastros.juizes', 'menu.cadastros.varas', 'menu.cadastros.comarcas',
    'menu.configuracoes', 'menu.configuracoes.dicionario',
    'menu.seguranca.perfis', 'menu.seguranca.usuarios', 'menu.seguranca.senha', 'menu.seguranca.auditoria',
    'menu.monitoramento.operadora', 'menu.monitoramento.homecare', 'menu.monitoramento.liminares',
    'menu.gerenciamento.relatorios', 'menu.gerenciamento.consulta_atendimentos'
)
WHERE ag.name = 'Administrativo padrão'
  AND p.active = true
ON CONFLICT DO NOTHING;

-- Atendimento padrão: área prestador + atendimentos
INSERT INTO group_permissions (access_group_id, permission_id)
SELECT ag.id, p.id
FROM access_groups ag
JOIN permissions p ON p.code IN (
    'menu.atendimento.operadora', 'menu.atendimento.homecare', 'menu.atendimento.liminares',
    'menu.atendimentos.historico',
    'menu.area_prestador.prescricoes', 'menu.area_prestador.cadastros', 'menu.area_prestador.relatorios'
)
WHERE ag.name = 'Atendimento padrão'
  AND p.active = true
ON CONFLICT DO NOTHING;

-- Emergência padrão
INSERT INTO group_permissions (access_group_id, permission_id)
SELECT ag.id, p.id
FROM access_groups ag
JOIN permissions p ON p.code = 'menu.emergencia'
WHERE ag.name = 'Emergência padrão'
  AND p.active = true
ON CONFLICT DO NOTHING;

-- Usuários por role (somente grupos ativos)
INSERT INTO user_groups (user_id, access_group_id)
SELECT u.id, ag.id
FROM users u
JOIN access_groups ag ON ag.name = 'Administrativo padrão' AND ag.active = true
WHERE u.role = 'OPERATOR'
ON CONFLICT DO NOTHING;

INSERT INTO user_groups (user_id, access_group_id)
SELECT u.id, ag.id
FROM users u
JOIN access_groups ag ON ag.name = 'Atendimento padrão' AND ag.active = true
WHERE u.role = 'PROVIDER'
ON CONFLICT DO NOTHING;

INSERT INTO user_groups (user_id, access_group_id)
SELECT u.id, ag.id
FROM users u
JOIN access_groups ag ON ag.name = 'Emergência padrão' AND ag.active = true
WHERE u.role = 'EMERGENCY_STAFF'
ON CONFLICT DO NOTHING;
