INSERT INTO data_dictionary_entry (code, context, sort_order, active)
VALUES
    ('PAGE_LOGIN_TITLE', 'AUTH', 10, true),
    ('FIELD_CNPJ_LABEL', 'COMMON', 20, true),
    ('EMERGENCY_FORM_TITLE', 'EMERGENCY', 30, true)
ON CONFLICT (code) DO NOTHING;

INSERT INTO data_dictionary_translation (entry_id, locale, name, description)
SELECT e.id, 'pt-BR', 'Entrar no sistema', 'Título exibido na tela inicial de autenticação'
FROM data_dictionary_entry e
WHERE e.code = 'PAGE_LOGIN_TITLE'
ON CONFLICT (entry_id, locale) DO NOTHING;

INSERT INTO data_dictionary_translation (entry_id, locale, name, description)
SELECT e.id, 'en-US', 'Sign in', 'Title shown on the sign-in screen'
FROM data_dictionary_entry e
WHERE e.code = 'PAGE_LOGIN_TITLE'
ON CONFLICT (entry_id, locale) DO NOTHING;

INSERT INTO data_dictionary_translation (entry_id, locale, name, description)
SELECT e.id, 'pt-BR', 'CNPJ', 'Número de registro da empresa'
FROM data_dictionary_entry e
WHERE e.code = 'FIELD_CNPJ_LABEL'
ON CONFLICT (entry_id, locale) DO NOTHING;

INSERT INTO data_dictionary_translation (entry_id, locale, name, description)
SELECT e.id, 'en-US', 'Tax ID', 'Company registration number'
FROM data_dictionary_entry e
WHERE e.code = 'FIELD_CNPJ_LABEL'
ON CONFLICT (entry_id, locale) DO NOTHING;

INSERT INTO data_dictionary_translation (entry_id, locale, name, description)
SELECT e.id, 'pt-BR', 'Atendimento emergencial', 'Título principal do formulário de emergência'
FROM data_dictionary_entry e
WHERE e.code = 'EMERGENCY_FORM_TITLE'
ON CONFLICT (entry_id, locale) DO NOTHING;

INSERT INTO data_dictionary_translation (entry_id, locale, name, description)
SELECT e.id, 'en-US', 'Emergency attendance', 'Main title for the emergency attendance form'
FROM data_dictionary_entry e
WHERE e.code = 'EMERGENCY_FORM_TITLE'
ON CONFLICT (entry_id, locale) DO NOTHING;
