package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PlanDTO(
        UUID id,
        String name,
        Boolean active,
        List<ProcedureSummaryDTO> procedures,
        Instant createdAt,
        Instant updatedAt
) {}
