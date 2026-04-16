package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.LoginResponse;
import com.neat.sgcbackofficebackend.entity.Company;
import com.neat.sgcbackofficebackend.entity.User;
import com.neat.sgcbackofficebackend.entity.UserRole;
import com.neat.sgcbackofficebackend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void login_userNotFound_throwsInvalidCredentials() {
        UUID companyId = UUID.randomUUID();
        when(userRepository.findByLoginAndCompany_Id("user", companyId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(companyId, "user", "secret"))
                .isInstanceOf(InvalidCredentialsException.class);

        verifyNoMoreInteractions(passwordEncoder, jwtService);
    }

    @Test
    void login_wrongPassword_throwsInvalidCredentials() {
        UUID companyId = UUID.randomUUID();
        User user = org.mockito.Mockito.mock(User.class);
        when(user.getPasswordHash()).thenReturn("stored-hash");
        when(userRepository.findByLoginAndCompany_Id("user", companyId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "stored-hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(companyId, "user", "wrong"))
                .isInstanceOf(InvalidCredentialsException.class);

        verifyNoMoreInteractions(jwtService);
    }

    @Test
    void login_success_returnsBearerTokenAndExpiresAt() {
        UUID companyId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant expiresAt = Instant.parse("2026-01-01T12:00:00Z");

        Company company = org.mockito.Mockito.mock(Company.class);
        when(company.getId()).thenReturn(companyId);

        User user = org.mockito.Mockito.mock(User.class);
        when(user.getId()).thenReturn(userId);
        when(user.getLogin()).thenReturn("user");
        when(user.getPasswordHash()).thenReturn("stored-hash");
        when(user.getCompany()).thenReturn(company);
        when(company.getLegalName()).thenReturn("Operadora Teste");
        when(user.getRole()).thenReturn(UserRole.PROVIDER);

        when(userRepository.findByLoginAndCompany_Id("user", companyId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret", "stored-hash")).thenReturn(true);
        when(jwtService.generateToken(userId, "user", companyId, UserRole.PROVIDER))
                .thenReturn(new JwtService.TokenResult("jwt-token-value", expiresAt));

        LoginResponse response = authService.login(companyId, "user", "secret");

        assertThat(response.token()).isEqualTo("jwt-token-value");
        assertThat(response.type()).isEqualTo("Bearer");
        assertThat(response.expiresAt()).isEqualTo(expiresAt);
        assertThat(response.userId()).isEqualTo(userId);
        assertThat(response.login()).isEqualTo("user");
        assertThat(response.name()).isEqualTo(null); // mock não define getName(); esperado null
        assertThat(response.email()).isEqualTo(null); // mock não define getEmail(); esperado null
        assertThat(response.companyId()).isEqualTo(companyId);
        assertThat(response.companyLegalName()).isEqualTo("Operadora Teste");
        assertThat(response.role()).isEqualTo(UserRole.PROVIDER);
        verify(jwtService).generateToken(eq(userId), eq("user"), eq(companyId), eq(UserRole.PROVIDER));
    }
}
