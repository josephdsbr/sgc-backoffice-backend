# Handoff Frontend — Cadastros, Senha, Prescrições e RBAC

Use este documento como **prompt de contexto** para implementar telas e integrações no frontend do backoffice SGC.

## Autenticação

- Login: `POST /api/auth/login` — body `{ companyId, login, password }`
- JWT inclui: `role` (`OPERATOR` | `PROVIDER` | `EMERGENCY_STAFF`) e `permissions` (array de strings, união dos grupos ativos)
- Header: `Authorization: Bearer <token>`

### Troca de senha (autoatendimento)

```
POST /api/auth/change-password
Authorization: Bearer ...
{
  "currentPassword": "...",
  "newPassword": "..."   // min 6 chars
}
→ 204 No Content
```

Reset administrativo de senha continua em `PUT /api/users/{id}` (OPERATOR), campo opcional `password`.

---

## Permissões de ação (RBAC)

Novos códigos no catálogo (migration V50):

| Código | Uso |
|--------|-----|
| `action.admin.create_provider_company` | Cadastrar empresa prestadora |
| `action.admin.create_user` | Cadastrar usuário em prestadora |
| `action.admin.manage_user_permissions` | Ajustar `groupIds` de usuário |

**Regra no backend:** `OPERATOR` tem acesso total; demais roles precisam do código no JWT `permissions`.

Menus existentes (somente UI): `menu.cadastros.exames`, `menu.cadastros.procedimentos`, `menu.cadastros.liminares`, `menu.cadastros.juizes`, `menu.cadastros.varas`, `menu.cadastros.comarcas`, `menu.area_prestador.prescricoes`.

---

## Procedimentos / Exames (mesma entidade)

Base: `/api/procedures`

Campo **`type`**: `EXAM` | `PROCEDURE` (legado = `PROCEDURE`).

| Método | Path | Auth | Notas |
|--------|------|------|-------|
| GET | `/api/procedures` | autenticado | Query: `code`, `name`, `description`, `type`, paginação |
| GET | `/api/procedures/{id}` | autenticado | |
| POST | `/api/procedures` | OPERATOR | Criação |
| PUT | `/api/procedures/{id}` | OPERATOR | Atualização |

**POST body exemplo:**
```json
{
  "code": "30701079",
  "type": "EXAM",
  "name": "Hemograma completo",
  "description": "...",
  "expectedApplicationMinutes": 30,
  "value": 45.90
}
```

Telas sugeridas: listagem com filtro `type`; formulário único com seletor Exame/Procedimento.

---

## Comarcas, Varas, Juízes

| Recurso | Base path | POST/PUT auth |
|---------|-----------|---------------|
| Comarcas | `/api/districts` | OPERATOR |
| Varas | `/api/courts` | OPERATOR; filtro `districtId` no GET |
| Juízes | `/api/judges` | OPERATOR; filtro `courtId` no GET |

**Comarca POST:**
```json
{ "name": "Comarca de São Paulo", "stateCode": "SP", "active": true }
```

**Vara POST:**
```json
{ "districtId": "uuid", "name": "1ª Vara Cível", "courtNumber": "1", "active": true }
```

**Juiz POST:**
```json
{ "courtId": "uuid", "name": "Dr. João Silva", "registryNumber": "12345-SP", "active": true }
```

Seed local (profile `local`): migration seed `V47__seed_local_judicial_references.sql`.

---

## Liminares

Base: `/api/injunctions`

| Método | Path | Auth |
|--------|------|------|
| GET | `/api/injunctions` | autenticado |
| GET | `/api/injunctions/{id}` | autenticado |
| POST | `/api/injunctions` | OPERATOR |
| PUT | `/api/injunctions/{id}` | OPERATOR |
| PATCH | `/api/injunctions/{id}/active` | OPERATOR — body `{ "active": true }` |

**POST body:**
```json
{
  "injunctionNumber": "LIM-2026-001",
  "beneficiaryId": "uuid",
  "emissionDate": "2026-05-01",
  "active": true,
  "professionalId": "uuid",
  "procedureId": "uuid",
  "districtId": "uuid",
  "courtId": "uuid",
  "judgeId": "uuid",
  "injunctionText": "...",
  "sessionQuantity": 12,
  "frequencyDetermined": "2x/semana"
}
```

Response inclui resumos de beneficiário, profissional, procedimento e referências judiciais.

Consulta por carteira (existente): `GET /api/beneficiaries/card/{cardNumber}` → `injunctions[]`.

---

## Empresas prestadoras e usuários (admin)

### Cadastrar prestadora

```
POST /api/companies/providers
Authorization: Bearer ...
Permissão: OPERATOR ou action.admin.create_provider_company

{
  "cnpj": "12345678000199",
  "legalName": "Clínica Exemplo LTDA",
  "tradeName": "Clínica Exemplo",
  "email": "contato@exemplo.com",
  "website": "https://...",
  "primaryPhone": "11999999999",
  "secondaryPhone": null,
  "active": true,
  "address": {
    "postalCode": "01310100",
    "street": "Av. Paulista",
    "number": "1000",
    "neighborhood": "Bela Vista",
    "city": "São Paulo",
    "country": "BR"
  }
}
→ 201 CompanyDTO (companyType = PROVIDER)
```

### Cadastrar usuário (admin)

```
POST /api/users/admin
Permissão: OPERATOR ou action.admin.create_user
Escopo: qualquer empresa com companyType PROVIDER

{
  "login": "prestador.admin",
  "email": "admin@prestador.com",
  "name": "Admin Prestador",
  "password": "Password1",
  "companyId": "uuid-prestadora",
  "role": "PROVIDER",
  "groupIds": ["uuid-grupo-atendimento"]
}
```

### Ajustar permissões do usuário

```
PATCH /api/users/{userId}/permissions
Permissão: OPERATOR ou action.admin.manage_user_permissions

{ "groupIds": ["uuid-grupo-1", "uuid-grupo-2"] }
```

Listar catálogo de permissões: `GET /api/permissions` (OPERATOR).  
Grupos: `/api/access-groups` (CRUD existente, OPERATOR).

---

## Prescrições médicas

Base: `/api/prescriptions`  
Módulo próprio; vínculo opcional com atendimento (`attendanceId`).

| Método | Path | Auth |
|--------|------|------|
| GET | `/api/prescriptions` | OPERATOR, PROVIDER |
| GET | `/api/prescriptions/{id}` | OPERATOR, PROVIDER |
| POST | `/api/prescriptions` | OPERATOR, PROVIDER |
| PUT | `/api/prescriptions/{id}` | OPERATOR, PROVIDER |
| PATCH | `/api/prescriptions/{id}/status` | OPERATOR, PROVIDER |

**Filtros GET:** `companyId`, `beneficiaryId`, `attendanceId`, `status` (`DRAFT`|`ISSUED`|`CANCELLED`), `issuedFrom`, `issuedTo`.

**POST exemplo:**
```json
{
  "companyId": "uuid-prestadora",
  "beneficiaryId": "uuid",
  "professionalId": "uuid",
  "attendanceId": "uuid-opcional",
  "status": "DRAFT",
  "issuedAt": "2026-05-23T12:00:00Z",
  "notes": "Renovar em 30 dias",
  "items": [
    {
      "medicationName": "Dipirona 500mg",
      "dosage": "1 comprimido",
      "frequency": "8/8h",
      "durationDays": 5,
      "instructions": "Se dor",
      "sortOrder": 0
    }
  ]
}
```

**Escopo:**
- OPERATOR: vê/filtra todas empresas (`companyId` opcional).
- PROVIDER: padrão = própria `companyId` do token; com permissões admin pode passar `companyId` de outra prestadora.

---

## Fluxos de tela sugeridos

1. **Cadastros → Exames / Procedimentos** — mesma API, filtro `type`.
2. **Cadastros → Comarcas → Varas → Juízes** — cascata nos formulários de liminar.
3. **Cadastros → Liminares** — CRUD + vínculo judicial.
4. **Admin → Empresas prestadoras** — `POST /api/companies/providers`.
5. **Admin → Usuários** — `POST /api/users/admin` + `PATCH .../permissions`.
6. **Segurança → Senha** — `POST /api/auth/change-password`.
7. **Área prestador → Prescrições** — listagem; opcional filtro por atendimento; criar/editar com itens.

---

## Erros HTTP

| Status | Quando |
|--------|--------|
| 400 | Validação / regra de negócio (`IllegalArgumentException`) |
| 401 | Login inválido / token ausente |
| 403 | Sem role ou permissão |
| 404 | Recurso não encontrado |
| 422 | RBAC (`RbacValidationException`) |

Corpo padrão: `{ "message", "path", "timestamp" }`.

---

## Prompt para o agente frontend

```
Implemente no backoffice SGC (Next.js) as telas e hooks de API descritos em
docs/FRONTEND_HANDOFF_CADASTROS_SENHA_PRESCRICOES.md.

Requisitos:
- Usar JWT existente; checar permissions[] para exibir menus de admin.
- Procedures: filtro EXAM/PROCEDURE; formulário compartilhado.
- CRUD comarcas/varas/juízes e liminares com selects em cascata.
- Admin: cadastro prestadora, usuário e edição de groupIds.
- Tela troca de senha chamando POST /api/auth/change-password.
- Módulo prescrições com lista, detalhe, itens de medicamento e vínculo opcional a attendanceId.
- Seguir padrões de API client, React Query e componentes já usados no projeto.
- Swagger local: http://localhost:8080/swagger-ui.html
```
