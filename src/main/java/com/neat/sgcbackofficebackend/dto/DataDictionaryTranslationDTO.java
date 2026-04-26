package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;
import java.util.UUID;

public record DataDictionaryTranslationDTO(
        UUID id,
        String locale,
        String name,
        String description,
        Instant updatedAt,
        UUID updatedBy
) {
}
