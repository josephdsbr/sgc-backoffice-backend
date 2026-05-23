package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;
import java.util.UUID;

public record CourtDTO(
        UUID id,
        UUID districtId,
        String districtName,
        String name,
        String courtNumber,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {}
