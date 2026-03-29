package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.ConfigIndicatorType;

import java.time.Instant;
import java.util.UUID;

public record ConfigIndicatorDTO(
        UUID id,
        String indicator,
        String description,
        ConfigIndicatorType type,
        String valueCode,
        Boolean active,
        Instant createdAt,
        Instant updatedAt
) {}
