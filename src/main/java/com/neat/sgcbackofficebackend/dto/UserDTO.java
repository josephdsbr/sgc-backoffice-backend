package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.UserRole;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record UserDTO(
        UUID id,
        String login,
        String name,
        String email,
        UUID companyId,
        String companyLegalName,
        UserRole role,
        List<UUID> groupIds,
        Instant createdAt,
        Instant updatedAt
) {}
