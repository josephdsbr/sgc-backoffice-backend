---
name: sgc-java-api
description: >-
  Java API conventions for SGC Backoffice Backend: Spring controllers, services,
  DTO records, JWT security, PreAuthorize, exception handling, SLF4J logging, and unit tests.
  Use when adding endpoints, services, DTOs, security rules, logs, or Mockito tests.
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

## Logs

Sempre implementar logs em operações relevantes (login, falhas de negócio, erros inesperados). Use **SLF4J** (`LoggerFactory.getLogger(Classe.class)`).

**Formato da mensagem** (texto fixo no início, para busca no Railway/ambiente):

```
ClassName.methodName - {info|warn|error|debug} - descrição e contexto
```

- `ClassName` = classe onde o log é emitido (ex.: `AuthService`, `RestExceptionHandler`)
- `methodName` = método Java que executa o trecho (ex.: `login`, `handleInvalidCredentials`)
- nível no texto = mesmo do `log.info` / `log.warn` / etc. (minúsculo: `info`, `warn`, `error`, `debug`)
- depois do terceiro `-`, descrição + placeholders SLF4J `{}`

Exemplo:

```java
private static final Logger log = LoggerFactory.getLogger(AuthService.class);

log.info(
        "AuthService.login - info - Login successful: userId={}, companyId={}, login={}",
        user.getId(), companyId, login);
log.warn(
        "RestExceptionHandler.handleInvalidCredentials - warn - Login failed: reason={}, companyId={}, login={}",
        ex.getReason(), ex.getCompanyId(), ex.getLogin());
log.error(
        "RestExceptionHandler.handleUnexpected - error - Unhandled error: path={}",
        path, ex);
```

**Níveis**

| Nível | Quando |
|-------|--------|
| `info` | Fluxo concluído com sucesso (ex.: login OK, recurso criado) |
| `warn` | Falha esperada de negócio/segurança (credenciais inválidas, validação) |
| `error` | Exceção não tratada ou falha técnica; passar `Throwable` como último arg quando houver stack |
| `debug` | Detalhe só para diagnóstico local (evitar volume em produção) |

**Nunca logar**: senha, `passwordHash`, JWT/token completo, dados sensíveis de saúde em claro.

Resposta HTTP ao cliente permanece genérica/amigável; detalhe técnico fica só no log.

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
