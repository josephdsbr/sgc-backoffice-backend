package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;
import java.util.UUID;

public record DistrictDTO(
        UUID id,
        String name,
        String stateCode,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {}
