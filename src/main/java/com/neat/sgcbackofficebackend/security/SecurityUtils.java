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

    public static boolean hasPermission(String permissionCode) {
        JwtPrincipal p = requireCurrentUser();
        if (p.role() == UserRole.OPERATOR) {
            return true;
        }
        return p.permissions().contains(permissionCode);
    }

    public static void requirePermission(String permissionCode) {
        if (!hasPermission(permissionCode)) {
            throw new AccessDeniedException("Missing permission: " + permissionCode);
        }
    }

    public static void requireOperatorOrPermission(String permissionCode) {
        JwtPrincipal p = requireCurrentUser();
        if (p.role() == UserRole.OPERATOR) {
            return;
        }
        if (!p.permissions().contains(permissionCode)) {
            throw new AccessDeniedException("Missing permission: " + permissionCode);
        }
    }
}
