# SGC Backoffice Backend

## Pré-requisitos

- Java 25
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

A aplicação usa o banco `sgc_backoffice` em `127.0.0.1:5433` (credenciais em `application.yml`). A porta 5433 evita conflito com um PostgreSQL instalado na máquina (que costuma usar 5432).

## Docker Compose

- **postgres**: PostgreSQL 16 exposto em **5433** no host (127.0.0.1:5433 → 5432 no container)  
  - DB: `sgc_backoffice`, user: `sgc_user`, password: `sgc_secret`

## Comandos Maven

- Rodar a aplicação: `mvn spring-boot:run`
- Compilar: `mvn compile`
- Testes: `mvn test`
- Empacotar: `mvn package`
- Flyway repair (em caso de checksum mismatch): `mvn flyway:repair`
