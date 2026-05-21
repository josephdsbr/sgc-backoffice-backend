package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AccessGroupDTO(
        UUID id,
        String name,
        boolean operator,
        boolean active,
        List<String> permissionCodes,
        Instant createdAt,
        Instant updatedAt
) {}
