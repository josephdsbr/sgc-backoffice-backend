# Diagrama do banco de dados (SGC Backoffice)

Diagrama ER atual do schema `sgc_backoffice`, gerado a partir das migrations Flyway.

## Mermaid ER (renderiza no GitHub / IDE)

```mermaid
erDiagram
    address ||--o| company : "address_id"
    address ||--o| beneficiaries : "address_id"
    company ||--o{ users : "company_id"
    plans ||--o{ beneficiaries : "plan_id"
    plans }o--o{ procedures : "plan_procedures"

    address {
        uuid id PK
        varchar postal_code
        varchar street
        varchar number
        varchar neighborhood
        varchar city
        varchar country
    }

    company {
        uuid id PK
        varchar company_type
        varchar tax_id
        varchar legal_name
        varchar trade_name
        varchar email
        varchar website
        varchar primary_phone
        varchar secondary_phone
        boolean active
        uuid address_id FK
        timestamp created_at
        timestamp updated_at
    }

    users {
        uuid id PK
        varchar login
        varchar email
        varchar password_hash
        uuid company_id FK
        timestamp created_at
        timestamp updated_at
    }

    plans {
        uuid id PK
        varchar name
        boolean active
        timestamp created_at
        timestamp updated_at
    }

    procedures {
        uuid id PK
        varchar code
        varchar name
        text description
        timestamp created_at
        timestamp updated_at
    }

    plan_procedures {
        uuid plan_id PK,FK
        uuid procedure_id PK,FK
    }

    beneficiaries {
        uuid id PK
        uuid plan_id FK
        boolean active
        varchar card_number
        date card_validity_date
        uuid address_id FK
        varchar home_phone
        varchar mobile_phone
        varchar rg
        varchar cpf
        varchar email
        date birth_date
        varchar responsible_name
        varchar responsible_cpf
        varchar responsible_rg
        timestamp created_at
        timestamp updated_at
    }
```

## Resumo das relações

| Tabela         | Relação        | Tabela relacionada   | Cardinalidade |
|----------------|----------------|------------------------|---------------|
| company        | address_id     | address                | N:1 (opcional) |
| users          | company_id     | company                | N:1           |
| beneficiaries  | plan_id        | plans                  | N:1           |
| beneficiaries  | address_id     | address                | N:1           |
| plan_procedures| plan_id        | plans                  | N:N           |
| plan_procedures| procedure_id   | procedures             | N:N           |

## Ordem das tabelas (dependências)

1. **address** – sem FKs  
2. **company** – depende de address  
3. **users** – depende de company  
4. **plans** – sem FKs  
5. **procedures** – sem FKs  
6. **plan_procedures** – depende de plans e procedures  
7. **beneficiaries** – depende de plans e address  
