package com.neat.sgcbackofficebackend.security;

import com.neat.sgcbackofficebackend.entity.UserRole;

import java.util.UUID;

/**
 * Dados do usuário autenticado extraídos do JWT.
 */
public record JwtPrincipal(UUID userId, String login, UUID companyId, UserRole role) {
}
