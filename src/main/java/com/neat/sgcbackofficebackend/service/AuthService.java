package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.LoginResponse;
import com.neat.sgcbackofficebackend.entity.User;
import com.neat.sgcbackofficebackend.entity.UserRole;
import com.neat.sgcbackofficebackend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * Autentica por companyId, login e senha. Retorna o resultado do JWT ou lança se inválido.
     */
    @Transactional(readOnly = true)
    public LoginResponse login(UUID companyId, String login, String password) {
        User user = userRepository.findByLoginAndCompany_Id(login, companyId)
                .orElseThrow(() -> new InvalidCredentialsException());

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        UserRole role = user.getRole() != null ? user.getRole() : UserRole.PROVIDER;
        JwtService.TokenResult result = jwtService.generateToken(
                user.getId(),
                user.getLogin(),
                user.getCompany().getId(),
                role
        );

        return new LoginResponse(
                result.token(),
                "Bearer",
                result.expiresAt(),
                user.getId(),
                user.getLogin(),
                user.getName(),
                user.getEmail(),
                user.getCompany().getId(),
                user.getCompany().getLegalName(),
                role
        );
    }
}
