# Domínio — referência rápida

## AttendanceController — métodos principais

| Método HTTP | Path | Role típico |
|-------------|------|-------------|
| POST | `/api/attendances` | PROVIDER |
| GET | `/api/attendances` | OPERATOR, PROVIDER |
| GET | `/api/attendances/{id}` | OPERATOR, PROVIDER |
| POST | `.../approve-start` | OPERATOR |
| POST | `.../gloss-start` | OPERATOR |
| POST | `.../start` | PROVIDER |
| POST | `.../finish` | PROVIDER |
| POST | `.../confirm-final` | OPERATOR |
| POST | `.../gloss-final` | OPERATOR |
| POST | `.../photos` | PROVIDER (multipart) |

Confirmar assinaturas e bodies nos DTOs: `CreateAttendanceRequest` (inclui `attendanceType`: OPERATOR, HOMECARE, INJUNCTION; `injunctionId` obrigatório se INJUNCTION), `StartAttendanceRequest`, `FinishAttendanceRequest`, `GlossAttendanceRequest`, `ConfirmFinalRequest`.

## PhotoMoment / PhotoSubject

Usados no upload de fotos e validação de pré-requisitos no `AttendanceService` (biometria no início, etc.).

## GlossReason

- `scope` alinhado a estágio START ou FINAL
- Seed/migrations em `V17`, `V24`

## CompanyType (Java)

`OPERATOR` / `PROVIDER` mapeados para `'O'` / `'P'` no banco (converter JPA onde existir).

## JWT

Claims usados pelo filtro: user id, login, company id, role (legado), **permissions** (`string[]`, união dos grupos ativos). Menu do front usa só `permissions`; `role` permanece para auditoria e `@PreAuthorize` legado.

## RBAC

- `GET /api/permissions` — catálogo `menu.*`
- CRUD `/api/access-groups` — body com `permissionCodes[]`; DELETE = soft delete + auditoria
- `POST/PUT /api/users` — body com `groupIds[]`
- Grupos padrão (migration V45): Administrativo padrão, Atendimento padrão, Emergência padrão

## O que atualizar junto com mudança de domínio

1. Enum Java + CHECK constraint SQL (nova migration)
2. `SecurityConfig` / `@PreAuthorize` se novo papel
3. `RestExceptionHandler` se nova exceção de negócio
4. Swagger `@Operation` no controller
5. Teste de service (`*ServiceTest`)
6. `docs/CREDENCIAIS_*` ou comentário SQL se credencial demo mudar
