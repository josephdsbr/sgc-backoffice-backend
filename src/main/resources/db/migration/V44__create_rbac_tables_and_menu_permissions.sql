-- RBAC: catálogo de permissões, grupos de acesso, vínculos e auditoria.

CREATE TABLE permissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(120) NOT NULL,
    description TEXT NOT NULL,
    module VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    CONSTRAINT uk_permissions_code UNIQUE (code)
);

CREATE INDEX idx_permissions_module ON permissions (module);
CREATE INDEX idx_permissions_active ON permissions (active);

CREATE TABLE access_groups (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(150) NOT NULL,
    operator BOOLEAN NOT NULL DEFAULT false,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    CONSTRAINT uk_access_groups_name UNIQUE (name)
);

CREATE INDEX idx_access_groups_active ON access_groups (active);
CREATE INDEX idx_access_groups_operator ON access_groups (operator);

CREATE TABLE group_permissions (
    access_group_id UUID NOT NULL REFERENCES access_groups(id) ON DELETE CASCADE,
    permission_id UUID NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (access_group_id, permission_id)
);

CREATE INDEX idx_group_permissions_permission_id ON group_permissions (permission_id);

CREATE TABLE user_groups (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    access_group_id UUID NOT NULL REFERENCES access_groups(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, access_group_id)
);

CREATE INDEX idx_user_groups_access_group_id ON user_groups (access_group_id);

CREATE TABLE access_group_audit_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    access_group_id UUID NOT NULL REFERENCES access_groups(id) ON DELETE CASCADE,
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    action VARCHAR(40) NOT NULL,
    summary TEXT,
    occurred_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    CONSTRAINT chk_access_group_audit_action CHECK (action IN (
        'CREATED', 'UPDATED', 'DEACTIVATED', 'REACTIVATED', 'PERMISSIONS_CHANGED'
    ))
);

CREATE INDEX idx_access_group_audit_group ON access_group_audit_events (access_group_id, occurred_at);

-- Catálogo menu.* (estável com o front e-VNT). UUIDs: apenas hex (0-9, a-f) no primeiro bloco — prefixo a4000001.
INSERT INTO permissions (id, code, description, module) VALUES
('a4000001-0000-4000-8000-000000000001', 'menu.atendimento.operadora', 'Atendimento operadora', 'prestador'),
('a4000001-0000-4000-8000-000000000002', 'menu.atendimento.homecare', 'Atendimento home care', 'prestador'),
('a4000001-0000-4000-8000-000000000003', 'menu.atendimento.liminares', 'Atendimento liminares', 'prestador'),
('a4000001-0000-4000-8000-000000000004', 'menu.atendimentos.historico', 'Histórico de atendimentos', 'prestador'),
('a4000001-0000-4000-8000-000000000005', 'menu.area_prestador.prescricoes', 'Área prestador — prescrições', 'prestador'),
('a4000001-0000-4000-8000-000000000006', 'menu.area_prestador.cadastros', 'Área prestador — cadastros', 'prestador'),
('a4000001-0000-4000-8000-000000000007', 'menu.area_prestador.relatorios', 'Área prestador — relatórios', 'prestador'),
('a4000001-0000-4000-8000-000000000008', 'menu.emergencia', 'Emergência móvel', 'prestador'),
('a4000001-0000-4000-8000-000000000009', 'menu.cadastros.exames', 'Cadastros — exames', 'cadastros'),
('a4000001-0000-4000-8000-000000000010', 'menu.cadastros.procedimentos', 'Cadastros — procedimentos', 'cadastros'),
('a4000001-0000-4000-8000-000000000011', 'menu.cadastros.beneficiarios', 'Cadastros — beneficiários', 'cadastros'),
('a4000001-0000-4000-8000-000000000012', 'menu.cadastros.prestadores', 'Cadastros — prestadores', 'cadastros'),
('a4000001-0000-4000-8000-000000000013', 'menu.cadastros.veiculos', 'Cadastros — veículos', 'cadastros'),
('a4000001-0000-4000-8000-000000000014', 'menu.cadastros.liminares', 'Cadastros — liminares', 'cadastros'),
('a4000001-0000-4000-8000-000000000015', 'menu.cadastros.juizes', 'Cadastros — juízes', 'cadastros'),
('a4000001-0000-4000-8000-000000000016', 'menu.cadastros.varas', 'Cadastros — varas', 'cadastros'),
('a4000001-0000-4000-8000-000000000017', 'menu.cadastros.comarcas', 'Cadastros — comarcas', 'cadastros'),
('a4000001-0000-4000-8000-000000000018', 'menu.configuracoes', 'Configurações', 'configuracoes'),
('a4000001-0000-4000-8000-000000000019', 'menu.configuracoes.dicionario', 'Configurações — dicionário de dados', 'configuracoes'),
('a4000001-0000-4000-8000-000000000020', 'menu.seguranca.perfis', 'Segurança — perfis de acesso', 'seguranca'),
('a4000001-0000-4000-8000-000000000021', 'menu.seguranca.usuarios', 'Segurança — usuários', 'seguranca'),
('a4000001-0000-4000-8000-000000000022', 'menu.seguranca.senha', 'Segurança — senha', 'seguranca'),
('a4000001-0000-4000-8000-000000000023', 'menu.seguranca.auditoria', 'Segurança — auditoria', 'seguranca'),
('a4000001-0000-4000-8000-000000000024', 'menu.monitoramento.operadora', 'Monitoramento operadora', 'gerenciamento'),
('a4000001-0000-4000-8000-000000000025', 'menu.monitoramento.homecare', 'Monitoramento home care', 'gerenciamento'),
('a4000001-0000-4000-8000-000000000026', 'menu.monitoramento.liminares', 'Monitoramento liminares', 'gerenciamento'),
('a4000001-0000-4000-8000-000000000027', 'menu.gerenciamento.relatorios', 'Gerenciamento — relatórios', 'gerenciamento'),
('a4000001-0000-4000-8000-000000000028', 'menu.gerenciamento.consulta_atendimentos', 'Gerenciamento — consulta atendimentos', 'gerenciamento')
ON CONFLICT (code) DO UPDATE SET
    description = EXCLUDED.description,
    module = EXCLUDED.module,
    active = true,
    updated_at = current_timestamp;
