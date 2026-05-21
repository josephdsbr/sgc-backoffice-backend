package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.LoginResponse;
import com.neat.sgcbackofficebackend.dto.LoginAddressDTO;
import com.neat.sgcbackofficebackend.dto.LoginCompanyDTO;
import com.neat.sgcbackofficebackend.dto.LoginUserDTO;
import com.neat.sgcbackofficebackend.entity.Address;
import com.neat.sgcbackofficebackend.entity.Company;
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
        User user = userRepository.findByLoginAndCompany_IdWithAccessGroups(login, companyId)
                .orElseThrow(() -> new InvalidCredentialsException());

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        UserRole role = user.getRole() != null ? user.getRole() : UserRole.PROVIDER;
        var permissionCodes = userPermissionService.resolvePermissionCodes(user);
        JwtService.TokenResult result = jwtService.generateToken(
                user.getId(),
                user.getLogin(),
                user.getCompany().getId(),
                role,
                permissionCodes
        );

        return new LoginResponse(
                result.token(),
                "Bearer",
                result.expiresAt(),
                toLoginUser(user, role),
                toLoginCompany(user.getCompany())
        );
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
