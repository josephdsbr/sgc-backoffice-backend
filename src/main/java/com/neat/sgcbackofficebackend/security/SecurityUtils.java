package com.neat.sgcbackofficebackend.security;

import com.neat.sgcbackofficebackend.entity.UserRole;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static JwtPrincipal requireCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new AccessDeniedException("Authentication required");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof JwtPrincipal jwtPrincipal) {
            return jwtPrincipal;
        }
        throw new AccessDeniedException("Invalid authentication");
    }

    public static void requireOperator() {
        JwtPrincipal p = requireCurrentUser();
        if (p.role() != UserRole.OPERATOR) {
            throw new AccessDeniedException("Operator role required");
        }
    }

    public static void requireProvider() {
        JwtPrincipal p = requireCurrentUser();
        if (p.role() != UserRole.PROVIDER) {
            throw new AccessDeniedException("Provider role required");
        }
    }

    public static void requireSameCompany(UUID companyId) {
        JwtPrincipal p = requireCurrentUser();
        if (p.role() == UserRole.PROVIDER && !p.companyId().equals(companyId)) {
            throw new AccessDeniedException("Company scope mismatch");
        }
    }
}
