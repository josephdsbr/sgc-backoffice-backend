package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpsertDataDictionaryTranslationRequest(
        @NotBlank @Size(max = 500) String name,
        String description
) {
}
