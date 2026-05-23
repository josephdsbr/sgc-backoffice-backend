package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.ProcedureType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProcedureDTO(
        UUID id,
        String code,
        ProcedureType type,
        String name,
        String description,
        Integer expectedApplicationMinutes,
        BigDecimal value,
        Instant createdAt,
        Instant updatedAt
) {}
