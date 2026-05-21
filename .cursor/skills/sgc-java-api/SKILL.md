---
name: sgc-java-api
description: >-
  Java API conventions for SGC Backoffice Backend: Spring controllers, services,
  DTO records, JWT security, PreAuthorize, exception handling, and unit tests.
  Use when adding endpoints, services, DTOs, security rules, or Mockito tests.
---

# API Java — SGC Backoffice

## Camadas

```
Controller  →  valida @Valid, extrai JwtPrincipal, HTTP status
Service     →  transações, regras, lança *Exception de domínio
Repository  →  Spring Data, queries por nome de método
Entity      →  JPA; enums com @Enumerated(STRING) quando VARCHAR
DTO         →  Java records; jakarta.validation no request
```

Não pular service para lógica de negócio. Não expor entities na API.

## Controller

- `@RestController` + `@RequestMapping("/api/...")`
- `@Tag` + `@Operation` (OpenAPI)
- `@Valid` em `@RequestBody`
- `SecurityUtils.requireCurrentUser()` → `JwtPrincipal`
- `@PreAuthorize("hasRole('PROVIDER')")` ou `hasAnyRole('OPERATOR','PROVIDER')` / `EMERGENCY_STAFF`
- Status: `CREATED` em POST que cria recurso; `ResponseEntity.ok` no resto
- Multipart: `@RequestPart` + `MultipartFile` (fotos atendimento)
- Header opcional: `X-Company-Id` (listagens multi-empresa para operadora)

## Service

- `@Service`, `@Transactional` (readOnly em consultas)
- Exceções tipadas em `service/`: `ResourceNotFoundException`, `InvalidCredentialsException`, `AttendanceConflictException`, `AttendancePrerequisiteException`, `InvalidAttendanceStatusException`, …
- `RestExceptionHandler` mapeia para 404, 401, 403, 409, 422 conforme tipo
- Corpo de erro: `{ message, path, timestamp }` (+ campos extras em conflitos)

## Segurança

- Login: `POST /api/auth/login` body `{ companyId, login, password }`
- JWT claims incluem `role` (`UserRole` → `ROLE_*` no Spring)
- Senhas: `PasswordEncoder` no `UserService`, nunca logar plain text
- Rotas públicas: ver `SecurityConfig` (login, CNPJ, swagger, alguns GET dicionário)

## DTO

- Records imutáveis em `dto/`
- Validação: `@NotBlank`, `@NotNull`, `@Size`, etc.
- Mapeamento entity→DTO no service ou métodos `private static` no controller (padrão existente)

## Testes

- `src/test/java/.../service/*Test.java`
- JUnit 5 + Mockito (`@ExtendWith(MockitoExtension.class)`)
- Mockar repositórios e `PasswordEncoder`; não subir contexto completo salvo IT dedicado
- Rodar: `mvn test`

## Anti-padrões neste projeto

- Não usar `ddl-auto: create` / alterar schema só em entity
- Não adicionar dependências sem necessidade
- Não duplicar validação de status de atendimento só no controller
- Comentários só para regra de negócio não óbvia

Domínio (status, roles): [sgc-domain](../sgc-domain/SKILL.md)
