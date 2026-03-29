package com.neat.sgcbackofficebackend.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProcedureDTO(
        UUID id,
        String code,
        String name,
        String description,
        Integer expectedApplicationMinutes,
        BigDecimal value,
        Instant createdAt,
        Instant updatedAt
) {}
