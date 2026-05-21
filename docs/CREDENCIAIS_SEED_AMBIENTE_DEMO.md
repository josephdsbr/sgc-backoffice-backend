# Credenciais de demonstração (seeds)

Documento para envio a usuários que vão testar o sistema com os **dados criados pelos scripts Flyway em `db/seed`** (profile Spring `local` ou `production` com seeds habilitados).

**Senha padrão de todos os usuários abaixo:** `password`

> **Atenção:** são credenciais fictícias para homologação. Não reutilize em produção real; altere senhas e dados após o primeiro acesso.

---

## Empresas (CNPJ sem formatação)

| Empresa (nome fantasia) | Tipo        | CNPJ           |
|-------------------------|-------------|----------------|
| Operadora Saúde         | Operadora   | `12345678000195` |
| Clínica Médica          | Prestadora  | `98765432000111` |
| SAMU Base Central / Rede Conveniada Liminar | Prestadora  | `11222333000181` |

**Profissionais (Rede Liminar, `GET /api/professionals?companyId=b0000001-0000-4000-8000-000000000003`):** Dr. Paulo Nascimento, Dra. Juliana Moura, Dr. Ricardo Alves — migration `V42`.

---

## Usuários e acesso

| Login                 | E-mail                          | Empresa (CNPJ)   | Perfil no sistema   | Senha     |
|-----------------------|---------------------------------|------------------|---------------------|-----------|
| `admin`               | `admin@operadorasaude.com.br`   | `12345678000195` | OPERATOR            | `password` |
| `usuario.clinica`     | `usuario@clinicamedica.com.br` | `98765432000111` | PROVIDER            | `password` |
| `emergencia.coordenador` | `coordenador@samubasecentral.local` | `11222333000181` | EMERGENCY_STAFF | `password` |
| `emergencia.tecnico`  | `tecnico@samubasecentral.local` | `11222333000181` | EMERGENCY_STAFF     | `password` |

O login na API de autenticação é o campo **login** (não necessariamente o e-mail).

---

## Exemplo com acompanhante (sem liminar)

| Campo | Valor |
|-------|--------|
| Beneficiária | Luciana Ferreira — CPF `44455566677`, cartão `CART004` |
| Atendimento (id fixo seed) | `b3000001-0000-4000-8000-000000000001` |
| `hasCompanion` | `true` |
| `injunctionId` | *(nulo — sem liminar)* |
| `attendanceType` | `OPERATOR` |
| Empresa / profissional | Clínica Médica / Dr. Roberto Silva |

Script: [`V40__seed_local_attendance_companion_without_injunction.sql`](../src/main/resources/db/seed/V40__seed_local_attendance_companion_without_injunction.sql) (profile `local`).

---

## Origem no código

- Usuários e hash BCrypt: [`V10__seed_local_data.sql`](../src/main/resources/db/seed/V10__seed_local_data.sql), [`V29__seed_local_emergency_company.sql`](../src/main/resources/db/seed/V29__seed_local_emergency_company.sql)
- Perfil `admin` como OPERATOR: [`V33__seed_local_admin_operator_role.sql`](../src/main/resources/db/seed/V33__seed_local_admin_operator_role.sql)
