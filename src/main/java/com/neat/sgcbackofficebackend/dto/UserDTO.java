package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;
import java.util.UUID;

public record UserDTO(
        UUID id,
        String login,
        String name,
        String email,
        UUID companyId,
        String companyLegalName,
        Instant createdAt,
        Instant updatedAt
) {}
