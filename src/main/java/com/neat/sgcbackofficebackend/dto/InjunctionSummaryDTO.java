package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record InjunctionSummaryDTO(
        UUID id,
        String injunctionNumber,
        LocalDate emissionDate,
        Boolean active,
        UUID professionalId,
        String professionalName,
        UUID procedureId,
        String procedureCode,
        String procedureName,
        String injunctionText,
        Integer sessionQuantity,
        String frequencyDetermined,
        Instant createdAt,
        Instant updatedAt
) {}
