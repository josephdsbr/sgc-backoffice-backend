package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.LoginResponse;
import com.neat.sgcbackofficebackend.entity.Address;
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
import java.util.List;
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

    @Mock
    private UserPermissionService userPermissionService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtService, userPermissionService);
    }

    @Test
    void login_userNotFound_throwsInvalidCredentials() {
        UUID companyId = UUID.randomUUID();
        when(userRepository.findByLoginAndCompany_IdWithAccessGroups("user", companyId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(companyId, "user", "secret"))
                .isInstanceOf(InvalidCredentialsException.class);

        verifyNoMoreInteractions(passwordEncoder, jwtService);
    }

    @Test
    void login_wrongPassword_throwsInvalidCredentials() {
        UUID companyId = UUID.randomUUID();
        User user = org.mockito.Mockito.mock(User.class);
        when(user.getPasswordHash()).thenReturn("stored-hash");
        when(userRepository.findByLoginAndCompany_IdWithAccessGroups("user", companyId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "stored-hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(companyId, "user", "wrong"))
                .isInstanceOf(InvalidCredentialsException.class);

        verifyNoMoreInteractions(jwtService);
    }

    @Test
    void login_success_returnsBearerTokenAndExpiresAt() {
        UUID companyId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID addressId = UUID.randomUUID();
        Instant expiresAt = Instant.parse("2026-01-01T12:00:00Z");

        Address address = org.mockito.Mockito.mock(Address.class);
        when(address.getId()).thenReturn(addressId);
        when(address.getPostalCode()).thenReturn("01310100");
        when(address.getStreet()).thenReturn("Av. Paulista");
        when(address.getNumber()).thenReturn("1000");
        when(address.getNeighborhood()).thenReturn("Bela Vista");
        when(address.getCity()).thenReturn("Sao Paulo");
        when(address.getCountry()).thenReturn("Brasil");

        Company company = org.mockito.Mockito.mock(Company.class);
        when(company.getId()).thenReturn(companyId);
        when(company.getTradeName()).thenReturn("Operadora Teste");
        when(company.getCnpj()).thenReturn("12345678000195");
        when(company.getEmail()).thenReturn("contato@operadora.com");
        when(company.getPrimaryPhone()).thenReturn("1133334444");
        when(company.getSecondaryPhone()).thenReturn("11999999999");
        when(company.getAddress()).thenReturn(address);

        User user = org.mockito.Mockito.mock(User.class);
        when(user.getId()).thenReturn(userId);
        when(user.getLogin()).thenReturn("user");
        when(user.getName()).thenReturn("Usuario Teste");
        when(user.getEmail()).thenReturn("user@operadora.com");
        when(user.getPasswordHash()).thenReturn("stored-hash");
        when(user.getCompany()).thenReturn(company);
        when(company.getLegalName()).thenReturn("Operadora Teste");
        when(user.getRole()).thenReturn(UserRole.PROVIDER);

        List<String> permissions = List.of("menu.atendimento.operadora", "menu.atendimentos.historico");
        when(userRepository.findByLoginAndCompany_IdWithAccessGroups("user", companyId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret", "stored-hash")).thenReturn(true);
        when(userPermissionService.resolvePermissionCodes(user)).thenReturn(permissions);
        when(jwtService.generateToken(userId, "user", companyId, UserRole.PROVIDER, permissions))
                .thenReturn(new JwtService.TokenResult("jwt-token-value", expiresAt));

        LoginResponse response = authService.login(companyId, "user", "secret");

        assertThat(response.token()).isEqualTo("jwt-token-value");
        assertThat(response.type()).isEqualTo("Bearer");
        assertThat(response.expiresAt()).isEqualTo(expiresAt);
        assertThat(response.user().id()).isEqualTo(userId);
        assertThat(response.user().login()).isEqualTo("user");
        assertThat(response.user().name()).isEqualTo("Usuario Teste");
        assertThat(response.user().email()).isEqualTo("user@operadora.com");
        assertThat(response.user().role()).isEqualTo(UserRole.PROVIDER);
        assertThat(response.company().id()).isEqualTo(companyId);
        assertThat(response.company().legalName()).isEqualTo("Operadora Teste");
        assertThat(response.company().tradeName()).isEqualTo("Operadora Teste");
        assertThat(response.company().cnpj()).isEqualTo("12345678000195");
        assertThat(response.company().email()).isEqualTo("contato@operadora.com");
        assertThat(response.company().primaryPhone()).isEqualTo("1133334444");
        assertThat(response.company().secondaryPhone()).isEqualTo("11999999999");
        assertThat(response.company().address().id()).isEqualTo(addressId);
        assertThat(response.company().address().postalCode()).isEqualTo("01310100");
        assertThat(response.company().address().street()).isEqualTo("Av. Paulista");
        verify(jwtService).generateToken(eq(userId), eq("user"), eq(companyId), eq(UserRole.PROVIDER), eq(permissions));
        verify(userPermissionService).resolvePermissionCodes(user);
    }
}
