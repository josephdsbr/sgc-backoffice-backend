# Flyway — checklist e tabelas principais

## Checklist nova migration

- [ ] Nome `V{n}__descricao_em_snake.sql` com `n` único em `db/migration/`
- [ ] Compatível com PostgreSQL 16
- [ ] Constraints batem com enums Java (`UserRole`, `AttendanceStatus`, …)
- [ ] Se altera `users.role`, atualizar `chk_users_role` na mesma migration
- [ ] Dados demo: CNPJ 14 dígitos sem máscara
- [ ] Documentar senha em claro no comentário SQL
- [ ] Rodar app ou `mvn test` (Flyway nos testes conforme `src/test/resources/application.yml`)

## Tabelas centrais (resumo)

| Tabela | Notas |
|--------|--------|
| `address` | Endereço; FK em `company`, `beneficiaries` |
| `company` | `company_type` O/P, `cnpj` UNIQUE |
| `users` | `login` UNIQUE, `role`, `name`, FK `company_id` |
| `attendances` | Fluxo prestadora/operadora |
| `emergency_*` | Atendimento emergência móvel |
| `data_dictionary_*` | i18n administrável |
| `gloss_reasons` | Motivos glosa START/FINAL |
| `config_indicators` | Regras (fotos, geo, concorrência) |

ER completo: `docs/database-uml.md`.

## CNPJs demo frequentes

| CNPJ | Uso típico |
|------|------------|
| `12345678000195` | Operadora Saúde (seed V10) |
| `98765432000111` | Clínica prestadora (seed V10) |
| `11222333000181` | SAMU / emergência (seed V29) |

## Seeds existentes (local)

- `V10__seed_local_data.sql` — base operadora/clínica/usuários
- `V14`, `V20`, `V29`, `V31`, `V32`, `V33`, `V40`, `V43` — profissionais, indicadores, emergência, roles, demos locais
- `V42` (migration) — médicos da Rede Conveniada Liminar (`11222333000181`)
- `V44` — tabelas RBAC + catálogo `menu.*`
- `V45` — grupos padrão Administrativo/Atendimento/Emergência + vínculo users por role

## Reparo Flyway

```bash
mvn flyway:repair
```

Use após editar migration já aplicada localmente (evitar em CI/prod).
