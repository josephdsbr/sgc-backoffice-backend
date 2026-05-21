package com.neat.sgcbackofficebackend.security;

import com.neat.sgcbackofficebackend.entity.UserRole;

import java.util.List;
import java.util.UUID;

/**
 * Dados do usuário autenticado extraídos do JWT.
 */
public record JwtPrincipal(
        UUID userId,
        String login,
        UUID companyId,
        UserRole role,
        List<String> permissions
) {
    public JwtPrincipal {
        permissions = permissions != null ? List.copyOf(permissions) : List.of();
    }
}
