package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record DataDictionaryDefinitionDTO(
        UUID id,
        String key,
        String section,
        Integer sortOrder,
        Boolean active,
        Instant createdAt,
        Instant updatedAt,
        List<DataDictionaryTranslationDTO> translations
) {
}
