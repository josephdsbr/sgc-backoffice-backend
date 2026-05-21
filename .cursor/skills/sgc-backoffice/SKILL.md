---
name: sgc-backoffice
description: >-
  Overview of the SGC Backoffice Backend (Java 21, Spring Boot 4, PostgreSQL,
  Flyway, JWT). Use when starting work in this repo, onboarding, choosing where
  to change code, or when the user mentions sgc-backoffice-backend without a
  specific layer.
---

# SGC Backoffice Backend

## Stack

| Camada | Tecnologia |
|--------|------------|
| Runtime | Java 21 |
| Framework | Spring Boot 4.0.x (Web, Data JPA, Security, Validation, Flyway) |
| DB | PostgreSQL 16 |
| Auth | JWT (jjwt), BCrypt, stateless |
| API docs | springdoc OpenAPI → `/swagger-ui.html` |
| Build | Maven (`mvn test`, `mvn spring-boot:run`) |

## Estrutura de pacotes

```
com.neat.sgcbackofficebackend
├── controller/   # REST /api/*
├── service/      # regras de negócio + exceções *Exception
├── repository/   # Spring Data JPA
├── entity/       # JPA + enums de domínio
├── dto/          # records de request/response
├── config/       # Security, OpenAPI, CORS (profile local)
├── security/     # JWT filter, JwtPrincipal, SecurityUtils
└── util/         # helpers HTTP, etc.
```

Recursos: `src/main/resources/application*.yml`, `db/migration/`, `db/seed/`.

## Perfis Spring

| Profile | Flyway | Notas |
|---------|--------|--------|
| (default) | só `db/migration` | Sem seeds |
| `local` | migration + `db/seed`, `out-of-order: true` | CORS localhost; dev |
| `colima` | igual default + `DB_HOST` VM | Docker no Colima |
| `production` | migration + seed (ver `application-production.yml`) | |

Subir DB: `docker compose up -d`. URL padrão em `application.yml` (`DB_HOST`, `DB_PORT`, …).

## Skills especializadas

- SQL / Flyway → [sgc-flyway](../sgc-flyway/SKILL.md)
- Código Java / API → [sgc-java-api](../sgc-java-api/SKILL.md)
- Regras de atendimento / roles → [sgc-domain](../sgc-domain/SKILL.md)

Detalhes de comandos e paths: [reference.md](reference.md)

## Checklist antes de implementar

1. Confirmar perfil (migration vs seed).
2. Ler controller/service **existente** do mesmo domínio.
3. Schema: nova migration (não `ddl-auto: update`).
4. `mvn test` após mudanças relevantes.
