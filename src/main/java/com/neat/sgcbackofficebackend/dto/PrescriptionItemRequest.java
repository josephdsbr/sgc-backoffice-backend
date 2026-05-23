package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PrescriptionItemRequest(
        @NotBlank @Size(max = 255) String medicationName,
        @Size(max = 100) String dosage,
        @Size(max = 100) String frequency,
        Integer durationDays,
        String instructions,
        Integer sortOrder
) {}
