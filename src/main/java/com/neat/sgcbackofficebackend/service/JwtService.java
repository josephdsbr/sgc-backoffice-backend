package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.config.JwtProperties;
import com.neat.sgcbackofficebackend.entity.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtProperties jwtProperties;
    private final SecretKey key;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Gera um JWT com subject = userId, claims login, companyId e role; expira em expirationMinutes.
     */
    public TokenResult generateToken(
            UUID userId,
            String login,
            UUID companyId,
            UserRole role,
            List<String> permissions
    ) {
        int minutes = jwtProperties.getExpirationMinutes();
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(minutes * 60L);
        List<String> permissionList = permissions != null ? permissions : List.of();

        String token = Jwts.builder()
                .subject(userId.toString())
                .claim("login", login)
                .claim("companyId", companyId.toString())
                .claim("role", role != null ? role.name() : UserRole.PROVIDER.name())
                .claim("permissions", permissionList)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(key)
                .compact();

        return new TokenResult(token, expiresAt);
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public record TokenResult(String token, Instant expiresAt) {}
}
