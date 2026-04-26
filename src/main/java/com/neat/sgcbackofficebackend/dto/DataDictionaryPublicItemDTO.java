package com.neat.sgcbackofficebackend.dto;

public record DataDictionaryPublicItemDTO(
        String key,
        String name,
        String description,
        String section
) {
}
