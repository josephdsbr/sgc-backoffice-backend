# SGC Backoffice Backend

Desenvolvimento com agentes (Cursor): ver [AGENTS.md](AGENTS.md) e skills em [.cursor/skills/](.cursor/skills/).

## Pré-requisitos

- Java 21
- Docker (para PostgreSQL em desenvolvimento)

## Desenvolvimento local

1. **Subir o PostgreSQL** (obrigatório antes de rodar a aplicação):

   ```bash
   docker compose up -d
   ```

2. **Rodar a aplicação**:

   ```bash
   mvn spring-boot:run
   ```

A aplicação usa o banco `sgc_backoffice` em `localhost:5432` (credenciais em `application.yml`). Se você já tiver um PostgreSQL na máquina usando a 5432, altere no `docker-compose.yaml` o mapeamento para `"5433:5432"` e em `application.yml` a URL para `jdbc:postgresql://localhost:5433/sgc_backoffice`.

## Docker Compose

- **postgres**: PostgreSQL 16 exposto em **5432** no host  
  - DB: `sgc_backoffice`, user: `sgc_user`, password: `sgc_secret`
  - Se der *connection refused*, confira se o container está no ar: `docker compose ps` e, se precisar, `docker compose up -d`
  - **Colima:** o port forwarding para `localhost` pode falhar. Use o profile `colima` para conectar pelo IP da VM:
    `mvn spring-boot:run -Dspring-boot.run.profiles=colima`  
    (o IP padrão é 192.168.64.2; se mudar, confira com `colima status` e use `DB_HOST=<ip>`)

## API / Swagger

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs  
Use o botão **Authorize** na Swagger UI para informar um JWT (Bearer) após fazer login em `POST /api/auth/login`.

### Autenticação e papéis

- Todas as rotas em `/api/**` exceto `POST /api/auth/login`, `GET /api/companies/cnpj/{cnpj}` e a documentação Swagger exigem header `Authorization: Bearer <token>`.
- Com o profile **`local`**, o backend habilita **CORS** para origens `http://localhost:*` e `http://127.0.0.1:*` (útil para o front em outra porta). Sem o profile `local`, não há configuração CORS explícita.
- O JWT inclui o claim `role`: **`PROVIDER`** (rede credenciada — solicita/inicia/finaliza atendimento) ou **`OPERATOR`** (operadora — aprovação/glosa).
- A coluna `users.role` define o papel no login; o padrão da migração é `PROVIDER`. Para testar fluxos de operadora, atualize um usuário para `OPERATOR` no banco.

### Fluxo de atendimento (resumo)

- **Profissionais da empresa:** `GET /api/professionals?companyId=<uuid>`
- **Atendimentos:** `POST /api/attendances`, `GET /api/attendances`, `GET /api/attendances/{id}`, transições `approve-start`, `gloss-start`, `start`, `finish`, `confirm-final`, `gloss-final`, upload `POST /api/attendances/{id}/photos`
- **Motivos de glosa:** `GET /api/gloss-reasons?stage=START|FINAL`

## Comandos Maven

- Rodar a aplicação: `mvn spring-boot:run`
- Compilar: `mvn compile`
- Testes: `mvn test`
- Empacotar: `mvn package`
- Flyway repair (em caso de checksum mismatch): `mvn flyway:repair`
