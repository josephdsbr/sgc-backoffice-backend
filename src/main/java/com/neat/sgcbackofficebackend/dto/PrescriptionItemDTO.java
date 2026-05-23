package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;
import java.util.UUID;

public record PrescriptionItemDTO(
        UUID id,
        String medicationName,
        String dosage,
        String frequency,
        Integer durationDays,
        String instructions,
        int sortOrder,
        Instant createdAt
) {}
