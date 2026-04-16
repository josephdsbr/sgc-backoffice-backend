# Guia de integração — Atendimento emergencial (ambulância / campo)

Este documento orienta o time de frontend a implementar o fluxo de **atendimento de eventos no campo**, alinhado à API `/api/emergency` e à ficha de referência (documento SGA / ficha VTR).

## Documentação interativa (contrato e schemas)

Com o backend em execução local:

- **Swagger UI:** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- No Swagger, localize o grupo **EmergencyAttendances** para ver métodos HTTP, parâmetros e modelos de request/response gerados a partir do código.

A especificação OpenAPI também pode ser obtida em `/v3/api-docs` (JSON), se o projeto estiver com SpringDoc habilitado.

## Autenticação

Todas as rotas abaixo (exceto login) exigem **JWT** no header:

```http
Authorization: Bearer <token>
```

Obtenção do token:

```http
POST /api/auth/login
Content-Type: application/json

{
  "companyId": "<uuid-da-empresa>",
  "login": "<login>",
  "password": "<senha>"
}
```

Perfis relevantes:

| Perfil     | Uso típico no fluxo emergencial                          |
|-----------|-----------------------------------------------------------|
| `PROVIDER` | Socorrista / equipe de campo: criar, editar, sinais vitais, procedimentos, fechar |
| `OPERATOR` | Igual ao provider nas rotas de campo **e** exclusivo na **revisão** pós-fechamento |

## Base URL da API emergencial

Prefixo: **`/api/emergency`**

| Método | Caminho | Papel | Descrição |
|--------|---------|-------|-----------|
| `GET` | `/patient-lookup/by-cpf/{cpf}` | `OPERATOR` ou `PROVIDER` | Pré-preenchimento se o CPF existir na base de beneficiários |
| `POST` | `/attendances` | `OPERATOR` ou `PROVIDER` | Cria ocorrência (número gerado pelo backend) |
| `PATCH` | `/attendances/{id}` | `OPERATOR` ou `PROVIDER` | Atualização parcial da ficha (apenas campos enviados) |
| `POST` | `/attendances/{id}/start` | `OPERATOR` ou `PROVIDER` | Marca início operacional (`OPEN` → `IN_PROGRESS`) |
| `POST` | `/attendances/{id}/vital-signs` | `OPERATOR` ou `PROVIDER` | Adiciona um registro de sinais vitais |
| `POST` | `/attendances/{id}/procedures` | `OPERATOR` ou `PROVIDER` | Adiciona um procedimento realizado |
| `POST` | `/attendances/{id}/close` | `OPERATOR` ou `PROVIDER` | Encerra o atendimento no campo |
| `POST` | `/attendances/{id}/review` | **`OPERATOR` apenas** | Revisão administrativa após fechado |
| `GET` | `/attendances` | `OPERATOR` ou `PROVIDER` | Lista paginada com filtros |
| `GET` | `/attendances/{id}` | `OPERATOR` ou `PROVIDER` | Detalhe completo (inclui vitais, procedimentos, auditoria) |

### Observação sobre feature flag

Se no ambiente estiver configurado `feature.emergency.enabled=false`, o serviço pode responder **403** com mensagem indicando fluxo desabilitado. Em desenvolvimento local o padrão costuma ser habilitado.

---

## Fluxo recomendado no campo (script lógico para o frontend)

Use este roteiro como **ordem sugerida de telas e chamadas**, compatível com operação em rede intermitente (salvar `id` da ocorrência assim que criar).

```text
1) (Opcional) Usuário informa CPF do paciente
   → GET /api/emergency/patient-lookup/by-cpf/{cpf}
   → Se found=true, pré-preencher nome, data de nascimento (birthDate), plano, telefones, carteira mascarada.
   → Não há vínculo automático: a ficha emergencial continua independente do beneficiário.

2) Abrir ocorrência / ficha
   → POST /api/emergency/attendances
   → Guardar response.id e response.occurrenceNumber (exibir na UI: "Ocorrência EMG-...").

3) Preencher/atualizar blocos conforme o usuário avança (salvar incrementalmente)
   → PATCH /api/emergency/attendances/{id}
   → Enviar apenas os campos alterados (merge no backend).

4) Quando a equipe efetivamente inicia o atendimento no local
   → POST /api/emergency/attendances/{id}/start
   → Estado passa a IN_PROGRESS (ajuste UX: botão "Iniciar atendimento" / chegada no local).

5) Durante o atendimento: sinais vitais (várias medições) e procedimentos (vários itens)
   → POST /api/emergency/attendances/{id}/vital-signs  (repetir N vezes)
   → POST /api/emergency/attendances/{id}/procedures    (repetir N vezes)

6) Ao finalizar no campo (término do transporte / liberação / óbito conforme ficha)
   → POST /api/emergency/attendances/{id}/close
   → Após isso, edição da ficha clínica principal fica bloqueada; revisão é etapa separada.

7) (Backoffice / operadora) Revisão pós-campo — somente OPERATOR
   → POST /api/emergency/attendances/{id}/review
```

### Sincronização offline (opcional)

- Persistir localmente: `attendanceId`, `occurrenceNumber`, último payload enviado e fila de `vital-signs` / `procedures` pendentes.
- Ao voltar conectividade, reenviar na ordem: PATCH pendentes → POST vitais/procedimentos → close.

---

## Estados da ocorrência (`EmergencyAttendanceStatus`)

| Valor | Significado sugerido na UI |
|-------|----------------------------|
| `OPEN` | Rascunho / ocorrência aberta, ainda não "iniciada" no sentido operacional |
| `IN_PROGRESS` | Atendimento em curso no local / transporte |
| `CLOSED` | Ficha encerrada pelo campo |
| `REVIEWED` | Revisão da operadora concluída |

Transições implementadas no backend: criação em `OPEN` → `start` → `IN_PROGRESS` → `close` → `CLOSED` → `review` (OPERATOR) → `REVIEWED`.

---

## Convenções de dados

### Datas e horários

- Campos `Instant` (JSON em ISO-8601 com offset ou `Z`): `occurrenceAt`, horários da equipe (`communicationAt`, `departureAt`, etc.), `measuredAt` nos sinais vitais.
- Se `occurrenceAt` não for enviado na criação, o backend preenche com o instante atual.

### CPF

- Sempre **11 dígitos** (com ou sem máscara na entrada; o backend normaliza).
- No lookup, o path pode incluir pontuação; garantir encoding correto na URL.

### Listas de flags (checkboxes do formulário)

Campos como `supportFlags`, `qtaFlags`, `natureFlags`, etc. são **`List<String>`** no JSON.

- Use **códigos estáveis** por opção (ex.: `POLICIA`, `RECUSOU_ATENDIMENTO`, `CLINICO`), em **MAIÚSCULAS**, sem espaços.
- O backend armazena como texto agregado; na resposta (`EmergencyAttendanceDTO`) voltam como **lista de strings** já separadas.
- **Alinhe os códigos exatos** com o documento de referência **SGA – Atendimento via ambulância** (PDF fornecido ao time): o PDF define os rótulos e agrupamentos da ficha; o frontend deve manter um mapa `codigo → label exibido` idêntico ao documento.

### Gravidade (`presumedSeverity` / `confirmedSeverity`)

Valores aceitos (enum `EmergencySeverity`):  
`ILESO`, `PEQUENA`, `MEDIA`, `SEVERA`, `MORTE`, `INDETERMINADA`  
Envio no JSON como **string** com o mesmo nome do enum.

### Revisão (`POST .../review`)

Corpo (`EmergencyReviewRequest`):

- `decision`: `APPROVED` | `NEEDS_COMPLEMENT` | `REJECTED`
- `notes`: opcional

---

## Mapeamento sugerido: seções da ficha (referência VTR/SAMU) → API

Use a tabela abaixo como guia de **binding**; valide os rótulos finais contra o PDF **SGA – Atendimento via ambulância (08.04.2026)**.

| Seção do formulário (conceitual) | Campos na API |
|----------------------------------|---------------|
| Identificação / local da ocorrência | `occurrenceAt`, `occurrencePlace`, `street`, `streetNumber`, `neighborhood`, `city`, `nearbyReference` |
| Paciente | `patientName`, `patientAge`, `patientCpf`, `patientDocument` |
| Apoio no local | `supportFlags` (ex.: polícia, bombeiros, trânsito, USA, outros) |
| Equipe | `teamNurse`, `teamNursingTechnician`, `teamDriver` |
| Horários (comunicação, deslocamento, local, saída, destino, retorno, base) | `communicationAt`, `departureAt`, `arrivalAt`, `departureFromSceneAt`, `destinationAt`, `returnAt`, `samuBaseAt` |
| QTA / término da ocorrência | `qtaFlags` |
| Natureza da ocorrência | `natureFlags` |
| Antecedentes | `antecedentFlags` (medicamentos: use um código + detalhe em texto livre via `notes` ou campo dedicado futuro) |
| Gravidade presumida / comprovada | `presumedSeverity`, `confirmedSeverity` |
| Avaliação no local | `localAssessmentFlags` |
| Exame físico (blocos) | `consciousnessFlags`, `motorFunctionFlags`, `skinMucosaFlags`, `respiratoryFlags`, `cardiovascularFlags`, `chiefComplaint` |
| Sinais vitais (múltiplos registros) | `POST .../vital-signs` — use `momentLabel` para `INICIO` / `FIM` ou timestamps distintos |
| Procedimentos (lista) | `POST .../procedures` — `procedureName` + `notes` opcional |
| Destino / observações finais | `destinationLabel`, `destinationOther`, `notes` |

---

## Exemplos mínimos de payload

### Criação

```json
POST /api/emergency/attendances
{
  "occurrencePlace": "Av. Principal, próximo ao mercado",
  "street": "Av. Principal",
  "streetNumber": "1000",
  "neighborhood": "Centro",
  "city": "Alagoa Nova",
  "patientAge": 45,
  "patientCpf": "12345678901",
  "supportFlags": ["POLICIA", "BOMBEIROS"],
  "teamDriver": "João Silva",
  "natureFlags": ["CLINICO"],
  "presumedSeverity": "MEDIA"
}
```

### Sinal vital (início/fim)

```json
POST /api/emergency/attendances/{id}/vital-signs
{
  "momentLabel": "INICIO",
  "bloodPressure": "120x80",
  "heartRate": 88,
  "respiratoryRate": 16,
  "oxygenSaturation": 98,
  "axillaryTemperature": 36.5,
  "glycemia": 110
}
```

### Procedimento

```json
POST /api/emergency/attendances/{id}/procedures
{
  "procedureName": "OXIGENIO",
  "notes": "3 L/min máscara"
}
```

### Revisão (operadora)

```json
POST /api/emergency/attendances/{id}/review
{
  "decision": "APPROVED",
  "notes": "Conferido com regulação."
}
```

---

## Resposta do lookup por CPF

`GET /api/emergency/patient-lookup/by-cpf/{cpf}`

- `found: false` → nenhum beneficiário com aquele CPF; seguir preenchimento manual.
- `found: true`, `source: "BENEFICIARY"` → sugerir `name`, `birthDate`, `planName`, `cardNumberMasked`, telefones; `beneficiaryId` é apenas referência informativa para a UI (não altera regras do atendimento emergencial).

---

## Referência ao documento PDF (SGA)

O time deve cruzar **cada checkbox e campo** do PDF **SGA – Atendimento via ambulância (08.04.2026)** com:

1. Um **código** estável (para as listas `*Flags`).
2. O **texto exibido** igual ao impresso no PDF.
3. A **ordem de telas** alinhada ao fluxo de campo descrito neste guia.

Se o arquivo PDF estiver apenas na máquina local, copie-o para a pasta `docs/` do repositório (ou anexe no sistema de gestão do projeto) para versionamento junto com este guia.

---

## Checklist rápido para QA

- [ ] Login retorna JWT e chamadas a `/api/emergency/**` retornam 200 (não 401/403).
- [ ] Criação retorna `occurrenceNumber` e `status` = `OPEN`.
- [ ] `start` altera para `IN_PROGRESS`.
- [ ] Vários POST de vital signs e procedures aparecem no `GET .../attendances/{id}`.
- [ ] `close` altera para `CLOSED` e bloqueia novo PATCH de dados clínicos.
- [ ] `review` só com usuário OPERATOR e apenas com status `CLOSED`.
- [ ] Lookup CPF com beneficiário inexistente retorna `found: false` sem erro.
