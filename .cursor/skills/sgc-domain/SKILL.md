---
name: sgc-domain
description: >-
  SGC Backoffice business domain: user roles OPERATOR PROVIDER EMERGENCY_STAFF,
  company types, attendance workflow and status transitions, gloss reasons,
  emergency ambulance API, beneficiaries, and demo credentials. Use when
  implementing or explaining attendance, auth roles, companies, or emergency flows.
---

# Domínio — SGC Backoffice

## Empresa (`company`)

| `company_type` | Significado |
|----------------|-------------|
| `O` | Operadora |
| `P` | Prestadora (rede credenciada, clínica, SAMU, etc.) |

`cnpj`: 14 dígitos, sem pontuação. Resolução pública: `GET /api/companies/cnpj/{cnpj}`.

## Usuário (`users`)

| `UserRole` | Quem é | Capacidades típicas |
|------------|--------|---------------------|
| `OPERATOR` | Operadora | Lista atendimentos de todas empresas; aprova/glosa início e fim |
| `PROVIDER` | Rede credenciada | CRUD atendimento da **própria** `company_id` |
| `EMERGENCY_STAFF` | Emergência móvel | APIs em `/api/emergency/*` |

Login exige **três** campos: `companyId` + `login` + `password` (mesmo login pode existir em empresas diferentes).

## Atendimento convencional (`AttendanceStatus`)

```
REQUESTED
  → approve-start / gloss-start  → START_APPROVED | START_GLOSSED
START_APPROVED → start → IN_PROGRESS
IN_PROGRESS → finish → FINISHED_PENDING_REVIEW
FINISHED_PENDING_REVIEW → confirm-final | gloss-final → FINISHED_CONFIRMED | FINISHED_GLOSSED
(cancelamento → CANCELLED)
```

Controller: `/api/attendances` — ver `AttendanceController` para paths exatos (`POST`, `approve-start`, `gloss-start`, `start`, `finish`, `confirm-final`, `gloss-final`, `photos`).

**Pré-requisitos** (service): fotos biometria no `START`, geo conforme `config_indicators` — falha com `AttendancePrerequisiteException`.

**Glosa:** `GET /api/gloss-reasons?stage=START|FINAL`.

**Operadora vs prestador:** listagem filtra por `JwtPrincipal`; operadora pode passar `X-Company-Id`.

## Emergência móvel

- Prefixo: `/api/emergency`
- Entidades: `EmergencyAttendance`, procedimentos, sinais vitais, diretrizes, mídia, auditoria
- Fluxo front: `docs/FRONTEND_EMERGENCY_AMBULANCE_FLOW.md`
- Status próprio: `EmergencyAttendanceStatus` (não confundir com `AttendanceStatus`)

## Outros agregados

| Área | Notas |
|------|--------|
| Beneficiários | Plano, cartão, endereço, responsável menor |
| Profissionais | `GET /api/professionals?companyId=` |
| Liminares | `injunctions` + procedimentos |
| Dicionário de dados | Admin + público com `locale` e fallback `pt-BR,en-US` |
| Indicadores | `config_indicators` — comportamento validação atendimento |

## Credenciais demo

**Seeds (profile `local`, senha `password`):** ver `docs/CREDENCIAIS_SEED_AMBIENTE_DEMO.md`.

**Migration V38** (todos ambientes com company por CNPJ, senha `Password`):

| Login | CNPJ | Role |
|-------|------|------|
| `admin.operadora` | 12345678000195 | OPERATOR |
| `clínica.operadora` | 12345678000195 | PROVIDER |
| `homecare.operadora` | 12345678000195 | PROVIDER |
| `liminar.operadora` | 11222333000181 | PROVIDER |
| `emergencia.administrador` | 12345678000195 | EMERGENCY_STAFF |
| `emergencia.tenico` | 12345678000195 | EMERGENCY_STAFF |

Detalhes de transições e gloss: [reference.md](reference.md)
