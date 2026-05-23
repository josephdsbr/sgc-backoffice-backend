package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;
import java.util.UUID;

public record JudgeDTO(
        UUID id,
        UUID courtId,
        String courtName,
        String name,
        String registryNumber,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {}
