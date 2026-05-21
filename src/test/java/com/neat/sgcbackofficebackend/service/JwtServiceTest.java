package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.config.JwtProperties;
import com.neat.sgcbackofficebackend.entity.UserRole;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET_256_BITS =
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    private JwtService newServiceWithExpirationMinutes(int minutes) {
        JwtProperties props = new JwtProperties();
        props.setSecret(SECRET_256_BITS);
        props.setExpirationMinutes(minutes);
        return new JwtService(props);
    }

    @Test
    void generateToken_embedsSubjectAndClaimsAndExpiration() {
        JwtService jwtService = newServiceWithExpirationMinutes(1);
        UUID userId = UUID.randomUUID();
        UUID companyId = UUID.randomUUID();

        List<String> permissions = List.of("menu.atendimento.operadora", "menu.emergencia");
        JwtService.TokenResult result = jwtService.generateToken(
                userId, "user-login", companyId, UserRole.PROVIDER, permissions);

        Claims claims = jwtService.parseClaims(result.token());
        assertThat(claims.getSubject()).isEqualTo(userId.toString());
        assertThat(claims.get("login", String.class)).isEqualTo("user-login");
        assertThat(claims.get("companyId", String.class)).isEqualTo(companyId.toString());
        assertThat(claims.get("role", String.class)).isEqualTo("PROVIDER");
        assertThat(claims.get("permissions", List.class)).containsExactlyElementsOf(permissions);

        Date exp = claims.getExpiration();
        assertThat(exp.toInstant()).isAfter(Instant.now().minusSeconds(5));
        assertThat(exp.toInstant()).isBefore(Instant.now().plusSeconds(125));
    }

    @Test
    void parseClaims_rejectsInvalidToken() {
        JwtService jwtService = newServiceWithExpirationMinutes(60);

        assertThatThrownBy(() -> jwtService.parseClaims("not-a-valid-jwt"))
                .isInstanceOf(JwtException.class);
    }
}
