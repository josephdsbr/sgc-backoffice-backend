CREATE TABLE data_dictionary_entry (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(120) NOT NULL UNIQUE,
    context VARCHAR(80),
    sort_order INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp
);

CREATE INDEX idx_data_dictionary_entry_context_sort
    ON data_dictionary_entry (context, sort_order);

CREATE TABLE data_dictionary_translation (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entry_id UUID NOT NULL REFERENCES data_dictionary_entry(id) ON DELETE CASCADE,
    locale VARCHAR(20) NOT NULL,
    name VARCHAR(500) NOT NULL,
    description TEXT,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT current_timestamp,
    updated_by UUID REFERENCES users(id)
);

CREATE UNIQUE INDEX uk_data_dictionary_translation_entry_locale
    ON data_dictionary_translation (entry_id, locale);

CREATE INDEX idx_data_dictionary_translation_locale
    ON data_dictionary_translation (locale);
