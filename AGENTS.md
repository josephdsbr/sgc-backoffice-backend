# SGC Backoffice Backend — guia para agentes

API Spring Boot do backoffice SGC (operadora, prestadoras, atendimentos, emergência móvel). Use **context engineering**: leia as skills em `.cursor/skills/` em vez de repetir convenções no chat.

## Quando ler qual skill

| Tarefa | Skill |
|--------|--------|
| Visão geral, stack, perfis, comandos | [sgc-backoffice](.cursor/skills/sgc-backoffice/SKILL.md) |
| Migrations Flyway, seeds, SQL, usuários demo | [sgc-flyway](.cursor/skills/sgc-flyway/SKILL.md) |
| Controller, service, DTO, JWT, testes | [sgc-java-api](.cursor/skills/sgc-java-api/SKILL.md) |
| Atendimentos, papéis, emergência, regras de negócio | [sgc-domain](.cursor/skills/sgc-domain/SKILL.md) |

## Regras rápidas (sempre)

- **Java 21**, Spring Boot 4, PostgreSQL 16, `ddl-auto: validate` — schema só via Flyway.
- Pacote base: `com.neat.sgcbackofficebackend`.
- Mudanças mínimas; seguir padrões existentes no arquivo vizinho.
- **Logs**: sempre em fluxos relevantes; mensagem `Class.Method - info|warn|error|debug - …` (ver [sgc-java-api — Logs](.cursor/skills/sgc-java-api/SKILL.md#logs)).
- Commits e PRs **somente** se o usuário pedir.
- Credenciais demo: [docs/CREDENCIAIS_SEED_AMBIENTE_DEMO.md](docs/CREDENCIAIS_SEED_AMBIENTE_DEMO.md) e migration `V38` (senha `Password`).

## Documentação humana

- [README.md](README.md) — subir Postgres, Swagger, fluxo resumido
- [docs/database-uml.md](docs/database-uml.md) — ER Mermaid
- [docs/FRONTEND_EMERGENCY_AMBULANCE_FLOW.md](docs/FRONTEND_EMERGENCY_AMBULANCE_FLOW.md) — fluxo emergência
