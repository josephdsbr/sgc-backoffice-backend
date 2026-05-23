package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.ChangePasswordRequest;
import com.neat.sgcbackofficebackend.dto.LoginResponse;
import com.neat.sgcbackofficebackend.security.JwtPrincipal;
import com.neat.sgcbackofficebackend.dto.LoginAddressDTO;
import com.neat.sgcbackofficebackend.dto.LoginCompanyDTO;
import com.neat.sgcbackofficebackend.dto.LoginUserDTO;
import com.neat.sgcbackofficebackend.entity.Address;
import com.neat.sgcbackofficebackend.entity.Company;
import com.neat.sgcbackofficebackend.entity.User;
import com.neat.sgcbackofficebackend.entity.UserRole;
import com.neat.sgcbackofficebackend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserPermissionService userPermissionService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            UserPermissionService userPermissionService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userPermissionService = userPermissionService;
    }

    /**
     * Autentica por companyId, login e senha. Retorna o resultado do JWT ou lança se inválido.
     */
    @Transactional(readOnly = true)
    public LoginResponse login(UUID companyId, String login, String password) {
        User user = userRepository.findByLoginAndCompany_IdForLogin(login, companyId)
                .orElseThrow(() -> InvalidCredentialsException.userNotFound(companyId, login));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw InvalidCredentialsException.invalidPassword(companyId, login, user.getId());
        }

        UserRole role = user.getRole() != null ? user.getRole() : UserRole.PROVIDER;
        var permissionCodes = userPermissionService.resolvePermissionCodes(user.getId());
        JwtService.TokenResult result = jwtService.generateToken(
                user.getId(),
                user.getLogin(),
                user.getCompany().getId(),
                role,
                permissionCodes
        );

        log.info(
                "AuthService.login - info - Login successful: userId={}, companyId={}, login={}, role={}, permissionCount={}",
                user.getId(),
                companyId,
                login,
                role,
                permissionCodes.size()
        );

        return new LoginResponse(
                result.token(),
                "Bearer",
                result.expiresAt(),
                toLoginUser(user, role),
                toLoginCompany(user.getCompany())
        );
    }

    @Transactional
    public void changePassword(JwtPrincipal principal, ChangePasswordRequest request) {
        User user = userRepository.findById(principal.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User", principal.userId()));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw InvalidCredentialsException.invalidPassword(
                    user.getCompany().getId(), user.getLogin(), user.getId());
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        log.info("AuthService.changePassword - info - Password changed: userId={}, companyId={}",
                user.getId(), user.getCompany().getId());
    }

    private static LoginUserDTO toLoginUser(User user, UserRole role) {
        return new LoginUserDTO(
                user.getId(),
                user.getLogin(),
                user.getName(),
                user.getEmail(),
                role
        );
    }

    private static LoginCompanyDTO toLoginCompany(Company company) {
        return new LoginCompanyDTO(
                company.getId(),
                company.getLegalName(),
                company.getTradeName(),
                company.getCnpj(),
                company.getEmail(),
                company.getPrimaryPhone(),
                company.getSecondaryPhone(),
                toLoginAddress(company.getAddress())
        );
    }

    private static LoginAddressDTO toLoginAddress(Address address) {
        if (address == null) {
            return null;
        }
        return new LoginAddressDTO(
                address.getId(),
                address.getPostalCode(),
                address.getStreet(),
                address.getNumber(),
                address.getNeighborhood(),
                address.getCity(),
                address.getCountry()
        );
    }
}
