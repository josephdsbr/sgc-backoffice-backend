package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.UserRole;

import java.time.Instant;
import java.util.UUID;

public record LoginResponse(
        String token,
        String type,
        Instant expiresAt,
        UUID userId,
        String login,
        String name,
        String email,
        UUID companyId,
        String companyLegalName,
        UserRole role
) {}
