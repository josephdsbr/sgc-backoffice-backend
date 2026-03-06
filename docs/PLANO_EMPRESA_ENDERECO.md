# Migration e Entity: Cadastro de empresas (Operadora / Prestadora)

## Contexto

- Projeto ainda não tem entities nem migrations; será o primeiro modelo de domínio.
- Flyway usa o path padrão: `src/main/resources/db/migration`.
- Nomenclatura: Flyway `V{número}__{descrição}.sql`; banco **snake_case**; Java **camelCase** e nomes que revelam intenção (Clean Code).

## Modelo de dados

### Tipo de empresa

- **Valores:** `O` (Operadora) e `P` (Prestadora).
- **Implementação:** enum no Java `CompanyType` (`OPERATOR`, `PROVIDER`) persistido como `CHAR(1)` no banco (`'O'`, `'P'`).

### Entidade principal: Company

- **Tabela:** `company` (uma tabela para os dois tipos, discriminado por `company_type`).
- **Campos (Java camelCase / DB snake_case em inglês):**

| Java | DB | Tipo DB | Descrição |
|------|-----|---------|-----------|
| id | id | UUID PK | Identificador único |
| companyType | company_type | CHAR(1) | 'O' ou 'P' |
| taxId | tax_id | VARCHAR(14) | Único, sem formatação |
| legalName | legal_name | VARCHAR(255) | Razão social |
| tradeName | trade_name | VARCHAR(255) | Nome fantasia (opcional) |
| email | email | VARCHAR(255) | E-mail |
| website | website | VARCHAR(500) | URL do site |
| primaryPhone | primary_phone | VARCHAR(20) | Telefone 1 |
| secondaryPhone | secondary_phone | VARCHAR(20) | Telefone 2 |
| active | active | BOOLEAN | Cadastro ativo |
| address | address_id | UUID FK | Relação com Address |
| createdAt | created_at | TIMESTAMP(6) | Criação |
| updatedAt | updated_at | TIMESTAMP(6) | Atualização |

- **Índice único** em `tax_id`; **índices** em `active` e em `company_type`.

### Entidade: Address

- **Tabela:** `address`.
- **Relação:** Company 1:1 com Address (FK `company.address_id` → `address.id`). Criar `address` antes de `company`.

| Java | DB | Tipo DB |
|------|-----|---------|
| id | id | UUID PK |
| postalCode | postal_code | VARCHAR(9) |
| street | street | VARCHAR(255) |
| number | number | VARCHAR(20) |
| neighborhood | neighborhood | VARCHAR(100) |
| city | city | VARCHAR(100) |
| country | country | VARCHAR(100) |

---

## Plano de implementação

### 1. Migrations Flyway (ordem)

- **V1__create_address_table.sql**
  - `CREATE TABLE address` com id (UUID), postal_code, street, number, neighborhood, city, country.

- **V2__create_company_table.sql**
  - `CREATE TABLE company` com todos os campos acima; `address_id` UUID REFERENCES address(id).
  - **Índice por tax_id:** criar índice único em `tax_id`; índices em `active` e em `company_type`.
  - Timestamps com default/trigger ou só na aplicação.

### 2. Enum e entities JPA

- **Enum:** `CompanyType` em `com.neat.sgcbackofficebackend.entity` com `OPERATOR('O')` e `PROVIDER('P')`, usando `CompanyTypeConverter` para persistir CHAR(1) no banco.

- **Entity Address:** `@Table(name = "address")`, colunas em inglês (postal_code, street, number, neighborhood, city, country).

- **Entity Company:** `@Table(name = "company")`, relação `@OneToOne` com `Address`. Colunas em inglês (company_type, tax_id, legal_name, trade_name, email, website, primary_phone, secondary_phone, active, address_id, created_at, updated_at).

### 3. Repositories

- `AddressRepository extends JpaRepository<Address, UUID>`.
- `CompanyRepository extends JpaRepository<Company, UUID>` com `findByTaxId`, `findByActiveTrue`, `findByCompanyType`.

---

## Resumo Clean Code / nomenclatura

- **Java (inglês):** classes e entidades em inglês (Address, Company, CompanyType); camelCase; nomes que revelam intenção: `primaryPhone` / `secondaryPhone`, `legalName`, `tradeName`, `taxId`, `postalCode`, `street`, `neighborhood`, `city`, `country`.
- **Banco:** tabelas e colunas em inglês, snake_case (address, company, postal_code, legal_name, company_type, tax_id, etc.); mapeamento via `@Column(name = "...")`.
