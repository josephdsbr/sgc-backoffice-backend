# Referência — SGC Backoffice Backend

## Comandos

```bash
docker compose up -d
mvn spring-boot:run
mvn spring-boot:run -Dspring-boot.run.profiles=local
mvn spring-boot:run -Dspring-boot.run.profiles=colima
mvn test
mvn compile
mvn flyway:repair   # checksum mismatch
```

## Endpoints públicos (sem JWT)

- `POST /api/auth/login`
- `GET /api/companies/cnpj/{cnpj}`
- `GET /api/public/data-dictionary?locale=...`
- GET admin data-dictionary definitions/translations (leitura)
- Swagger / v3/api-docs

Demais rotas `/api/**` exigem `Authorization: Bearer <token>`.

## Controllers (prefixo `/api`)

| Controller | Path |
|------------|------|
| AuthController | `/auth` |
| CompanyController | `/companies` |
| UserController | `/users` |
| PermissionController | `/permissions` |
| AccessGroupController | `/access-groups` |
| AttendanceController | `/attendances` |
| EmergencyAttendanceController | `/emergency` |
| BeneficiaryController | `/beneficiaries` |
| ProfessionalController | `/professionals` |
| ProcedureController | `/procedures` |
| PlanController | `/plans` |
| GlossReasonController | `/gloss-reasons` |
| ConfigIndicatorSettingController | `/config-indicators` |
| PublicDataDictionaryController | `/public/data-dictionary` |
| AdminDataDictionaryController | `/admin/data-dictionary` |

## Configuração app

- JWT: `app.jwt.secret`, `app.jwt.expiration-minutes`
- Dicionário: `app.data-dictionary.fallback-locales` (default `pt-BR,en-US`)

## Docs no repo

- `docs/CREDENCIAIS_SEED_AMBIENTE_DEMO.md`
- `docs/database-uml.md`
- `docs/FRONTEND_EMERGENCY_AMBULANCE_FLOW.md`
- `docs/PLANO_EMPRESA_ENDERECO.md`
