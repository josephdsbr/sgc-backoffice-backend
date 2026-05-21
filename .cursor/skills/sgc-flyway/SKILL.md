---
name: sgc-flyway
description: >-
  Flyway migrations and seed SQL for SGC Backoffice Backend PostgreSQL schema.
  Use when creating or editing files under db/migration or db/seed, changing
  users/companies schema, BCrypt password hashes, upsert SQL, or database demo
  data.
---

# Flyway — SGC Backoffice

## Dois classpath

| Pasta | Quando roda | Versão |
|-------|-------------|--------|
| `src/main/resources/db/migration/` | Sempre (prod e dev) | `V{n}__snake_description.sql` |
| `src/main/resources/db/seed/` | Profiles `local` e `production` | Mesmo padrão `V{n}__...` |

**Regra crítica:** um número `V{n}` não pode existir em **migration e seed** ao mesmo tempo. Seeds usam números que não colidem com migrations já publicadas (ex.: V10 seed vs V10 migration — comentário em `application-local.yml`).

Próxima migration: maior `V*` em `db/migration/` + 1 (hoje até V38).

## Convenções SQL

- Tabelas/colunas: **inglês**, **snake_case** (`company_id`, `created_at`).
- PK: `UUID` + `gen_random_uuid()` onde aplicável.
- Timestamps: `TIMESTAMP(6)`, `current_timestamp`.
- Enums no DB: `VARCHAR` + `CHECK (role IN (...))` — alinhar com enums Java.
- **Não** alterar migrations já aplicadas em ambientes compartilhados; criar nova `V{n+1}__...`.

## Senhas em SQL

- Aplicação usa `BCryptPasswordEncoder` (strength 10).
- Gerar hash antes de colar na migration:

```bash
# após mvn compile + classpath (ou snippet Java no projeto)
# plain text ex.: Password ou password (documentar qual)
```

- Seeds locais antigos usam hash de `password`; migration `V38` usa `Password`.

## Padrões úteis

**Upsert por login** (quando `company` pode já existir por CNPJ):

```sql
INSERT INTO users (id, login, email, password_hash, company_id, role, name)
SELECT gen_random_uuid(), 'login', 'email@demo.sgc.neat', '<bcrypt>', c.id, 'PROVIDER', 'Nome'
FROM company c WHERE c.cnpj = '12345678000195' LIMIT 1
ON CONFLICT (login) DO UPDATE SET
    email = EXCLUDED.email,
    password_hash = EXCLUDED.password_hash,
    company_id = EXCLUDED.company_id,
    role = EXCLUDED.role,
    name = EXCLUDED.name,
    updated_at = current_timestamp;
```

`INSERT ... SELECT ... WHERE cnpj = ...` sem linha em `company` → **não insere** (evita FK error em DB vazio).

**Dados mínimos em migration** (ex. gloss reasons, data dictionary): `INSERT` idempotente ou verificar existência.

## Seeds vs migration de negócio

| Tipo | Onde |
|------|------|
| Schema, índices, constraints, dados obrigatórios em todos ambientes | `db/migration/` |
| Demo/local: empresas, usuários, beneficiários fictícios | `db/seed/` |
| Usuários demo também em produção homolog | migration tipo `V38__upsert_...` ou seed conforme política do time |

Atualizar `docs/CREDENCIAIS_SEED_AMBIENTE_DEMO.md` quando mudar logins de demonstração.

## Profile local

`application-local.yml`: `flyway.locations` inclui seed; `out-of-order: true` para versões legadas.

Checklist: [reference.md](reference.md)
