package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.CreateUserRequest;
import com.neat.sgcbackofficebackend.dto.UpdateUserPermissionsRequest;
import com.neat.sgcbackofficebackend.dto.UpdateUserRequest;
import com.neat.sgcbackofficebackend.dto.UserDTO;
import com.neat.sgcbackofficebackend.entity.AccessGroup;
import com.neat.sgcbackofficebackend.entity.Company;
import com.neat.sgcbackofficebackend.entity.CompanyType;
import com.neat.sgcbackofficebackend.entity.User;
import com.neat.sgcbackofficebackend.entity.UserRole;
import com.neat.sgcbackofficebackend.repository.CompanyRepository;
import com.neat.sgcbackofficebackend.repository.UserRepository;
import com.neat.sgcbackofficebackend.security.JwtPrincipal;
import com.neat.sgcbackofficebackend.security.PermissionCodes;
import com.neat.sgcbackofficebackend.security.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccessGroupService accessGroupService;
    private final CompanyService companyService;

    public UserService(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            PasswordEncoder passwordEncoder,
            AccessGroupService accessGroupService,
            CompanyService companyService
    ) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.passwordEncoder = passwordEncoder;
        this.accessGroupService = accessGroupService;
        this.companyService = companyService;
    }

    @Transactional(readOnly = true)
    public Page<UserDTO> findAll(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public UserDTO getById(UUID id) {
        User user = userRepository.findByIdWithAccessGroups(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        return toDTO(user);
    }

    @Transactional
    public UserDTO create(CreateUserRequest request) {
        return createInternal(request, null);
    }

    @Transactional
    public UserDTO createAsAdmin(CreateUserRequest request, JwtPrincipal actor) {
        assertCanCreateUser(actor, request.companyId());
        return createInternal(request, actor);
    }

    @Transactional
    public UserDTO update(UUID id, UpdateUserRequest request) {
        User user = userRepository.findByIdWithAccessGroups(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        String email = request.email().trim();
        if (userRepository.existsByEmail(email) && !email.equalsIgnoreCase(user.getEmail())) {
            throw new IllegalArgumentException("Email already in use: " + email);
        }
        user.setEmail(email);
        user.setName(request.name() != null ? request.name().trim() : null);
        if (request.password() != null && !request.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        user.setRole(request.role() != null ? request.role() : UserRole.PROVIDER);
        user.setAccessGroups(accessGroupService.resolveActiveGroupsOrThrow(request.groupIds()));
        userRepository.save(user);
        return getById(id);
    }

    @Transactional
    public UserDTO updatePermissions(UUID id, UpdateUserPermissionsRequest request, JwtPrincipal actor) {
        SecurityUtils.requireOperatorOrPermission(PermissionCodes.MANAGE_USER_PERMISSIONS);
        User user = userRepository.findByIdWithAccessGroups(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        assertCanManageUserCompany(actor, user.getCompany().getId());
        user.setAccessGroups(accessGroupService.resolveActiveGroupsOrThrow(request.groupIds()));
        userRepository.save(user);
        log.info("UserService.updatePermissions - info - User permissions updated: userId={}, actorId={}, groupCount={}",
                id, actor.userId(), request.groupIds() != null ? request.groupIds().size() : 0);
        return getById(id);
    }

    @Transactional
    public User create(String login, String email, String plainPassword, Company company) {
        if (userRepository.existsByLogin(login)) {
            throw new IllegalArgumentException("Login already in use: " + login);
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already in use: " + email);
        }
        User user = new User();
        user.setLogin(login);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(plainPassword));
        user.setCompany(company);
        return userRepository.save(user);
    }

    private UserDTO createInternal(CreateUserRequest request, JwtPrincipal actor) {
        if (userRepository.existsByLogin(request.login().trim())) {
            throw new IllegalArgumentException("Login already in use: " + request.login());
        }
        if (userRepository.existsByEmail(request.email().trim())) {
            throw new IllegalArgumentException("Email already in use: " + request.email());
        }
        Company company = companyRepository.findById(request.companyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company", request.companyId()));
        if (company.getCompanyType() != CompanyType.PROVIDER) {
            throw new IllegalArgumentException("Users can only be created for provider companies");
        }
        List<AccessGroup> groups = accessGroupService.resolveActiveGroupsOrThrow(request.groupIds());

        User user = new User();
        user.setLogin(request.login().trim());
        user.setEmail(request.email().trim());
        user.setName(request.name() != null ? request.name().trim() : null);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setCompany(company);
        user.setRole(request.role() != null ? request.role() : UserRole.PROVIDER);
        user.setAccessGroups(groups);
        user = userRepository.save(user);
        if (actor != null) {
            log.info("UserService.createAsAdmin - info - User created: userId={}, companyId={}, actorId={}",
                    user.getId(), company.getId(), actor.userId());
        }
        return getById(user.getId());
    }

    private void assertCanCreateUser(JwtPrincipal actor, UUID targetCompanyId) {
        SecurityUtils.requireOperatorOrPermission(PermissionCodes.CREATE_USER);
        assertCanManageUserCompany(actor, targetCompanyId);
        companyService.loadProviderCompany(targetCompanyId);
    }

    private void assertCanManageUserCompany(JwtPrincipal actor, UUID targetCompanyId) {
        if (actor.role() == UserRole.OPERATOR) {
            return;
        }
        if (SecurityUtils.hasPermission(PermissionCodes.CREATE_USER)
                || SecurityUtils.hasPermission(PermissionCodes.MANAGE_USER_PERMISSIONS)) {
            companyService.loadProviderCompany(targetCompanyId);
            return;
        }
        throw new AccessDeniedException("Cannot manage users for company: " + targetCompanyId);
    }

    private UserDTO toDTO(User e) {
        List<UUID> groupIds = e.getAccessGroups() == null
                ? List.of()
                : e.getAccessGroups().stream().map(AccessGroup::getId).sorted().toList();
        return new UserDTO(
                e.getId(),
                e.getLogin(),
                e.getName(),
                e.getEmail(),
                e.getCompany().getId(),
                e.getCompany().getLegalName(),
                e.getRole(),
                groupIds,
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
